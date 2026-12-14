package io.github.arsenmaratov.trailwatch.bot;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hike;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.service.ContactService;
import io.github.arsenmaratov.trailwatch.service.HikeService;
import io.github.arsenmaratov.trailwatch.service.HikerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

// Everything about a hike in the bot:
// 1. new hike: route -> turnaround -> return -> alert time -> summary with Yes/No (kept in HikeDraftStore)
// 2. running hike: status, "I'm back safe", extend, cancel. The contacts are told about each change.
// The rules (one hike at a time, times in order, status changes) live in HikeService and Hike.
@Component
public class HikeFlow {
    private final HikerService hikerService;
    private final HikeService hikeService;
    private final ContactService contactService;
    private final PendingStore pendingStore;
    private final HikeDraftStore draftStore;
    private final BotReplies replies;
    // times are typed and shown in this zone, stored as Instant (UTC)
    private final ZoneId zone;

    public HikeFlow(HikerService hikerService, HikeService hikeService, ContactService contactService,
                    PendingStore pendingStore, HikeDraftStore draftStore, BotReplies replies,
                    @Value("${trailwatch.time-zone:Asia/Bishkek}") String timeZone){
        this.hikerService = hikerService;
        this.hikeService = hikeService;
        this.contactService = contactService;
        this.pendingStore = pendingStore;
        this.draftStore = draftStore;
        this.replies = replies;
        this.zone = ZoneId.of(timeZone);
    }

    // --- new hike ---

    // "Start a hike" tapped. A hiker already on a hike sees that hike instead.
    public void startDraft(long chatId){
        Hiker hiker = hikerService.getHikerByChatId(chatId);
        Optional<Hike> current = hikeService.findCurrentHike(hiker);
        if(current.isPresent()){
            replies.send(chatId, "You already have a hike in progress.\n\n" + describe(current.get()),
                    Menus.hikeMenu(current.get()));
            return;
        }
        hikeService.checkCanStartHike(hiker);   // no contacts: the router shows "Add at least one contact first."
        draftStore.put(chatId, new HikeDraft());
        pendingStore.put(chatId, PendingAction.WAITING_HIKE_ROUTE);
        replies.send(chatId, "New hike, step 1 of 4.\nSend the route, for example: Uchitel peak via Ratsek hut");
    }

    // Typed answer to one of the hike questions. Wrong input throws BusinessException:
    // the router shows why and the bot keeps waiting for the same step.
    public void handleTypedStep(Message message){
        long chatId = message.getChatId();
        String text = message.getText().trim();
        HikeDraft draft = requireDraft(chatId);

        switch (pendingStore.get(chatId)) {
            case WAITING_HIKE_ROUTE -> {
                Hike.checkRoute(text);
                draft.setRoute(text);
                pendingStore.put(chatId, PendingAction.WAITING_HIKE_TURNAROUND);
                replies.send(chatId, "Step 2 of 4.\nWhat is your turnaround time? At this time you turn back, "
                        + "summit or not. Send a time like 05:30.");
            }
            case WAITING_HIKE_TURNAROUND -> {
                draft.setTurnaroundTime(HikeTimes.nextAfter(HikeTimes.parse(text), Instant.now(), zone));
                pendingStore.put(chatId, PendingAction.WAITING_HIKE_RETURN);
                replies.send(chatId, "Turnaround: " + format(draft.getTurnaroundTime())
                        + "\n\nStep 3 of 4.\nWhen will you be back? Send a time like 14:00.");
            }
            case WAITING_HIKE_RETURN -> {
                draft.setReturnTime(HikeTimes.nextAfter(HikeTimes.parse(text), draft.getTurnaroundTime(), zone));
                pendingStore.put(chatId, PendingAction.WAITING_HIKE_DEADLINE);
                replies.send(chatId, "Back by: " + format(draft.getReturnTime())
                        + "\n\nStep 4 of 4.\nWhen should your contacts be alerted if you haven't checked in? "
                        + "Pick one or send a time like 16:00.", Menus.deadlineMenu());
            }
            case WAITING_HIKE_DEADLINE -> {
                draft.setDeadline(HikeTimes.nextAfter(HikeTimes.parse(text), draft.getReturnTime(), zone));
                askToConfirm(chatId, draft);
            }
            default -> replies.send(chatId, "Please tap Yes or No under the summary above.");
        }
    }

    // Step 4 by button: "+1 h" etc. after the return time
    public void chooseDeadline(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        HikeDraft draft = requireDraft(chatId);
        long minutes = Long.parseLong(callbackQuery.getData().substring("hikeDeadline:".length()));
        draft.setDeadline(draft.getReturnTime().plus(Duration.ofMinutes(minutes)));
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(), "Alert time: " + format(draft.getDeadline()));
        askToConfirm(chatId, draft);
    }

    private void askToConfirm(long chatId, HikeDraft draft){
        pendingStore.put(chatId, PendingAction.WAITING_HIKE_CONFIRM);
        replies.send(chatId, "Your hike:\n"
                + "Route: " + draft.getRoute() + "\n"
                + "Turnaround: " + format(draft.getTurnaroundTime()) + "\n"
                + "Back by: " + format(draft.getReturnTime()) + "\n"
                + "Alert contacts at: " + format(draft.getDeadline()) + "\n\n"
                + "Start the hike? Your contacts will be told.",
                Menus.yesNo("hikeConfirmYes", "hikeConfirmNo"));
    }

    // "Yes": save the hike and tell the contacts
    public void confirmDraft(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        HikeDraft draft = requireDraft(chatId);
        // cleared first: if createHike refuses (e.g. the turnaround time has passed meanwhile),
        // the hiker starts again from "Start a hike"
        pendingStore.remove(chatId);
        draftStore.remove(chatId);
        Hiker hiker = hikerService.getHikerByChatId(chatId);
        Hike hike = hikeService.createHike(hiker, draft.getRoute(),
                draft.getTurnaroundTime(), draft.getReturnTime(), draft.getDeadline());
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Hike started. Have a good climb!\n\n" + describe(hike), Menus.hikeMenu(hike));
        notifyContacts(hiker, hiker.getName() + " started a hike: " + hike.getRoute() + ".\n"
                + "Back by " + format(hike.getReturnTime()) + ".\n"
                + "If " + hiker.getName() + " hasn't checked in by " + format(hike.getDeadline())
                + ", you will get an alert.");
    }

    // "No": throw the draft away
    public void cancelDraft(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        discardDraft(chatId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(), "Hike not started.", Menus.hikerMainMenu());
    }

    // also used by /start
    public void discardDraft(long chatId){
        draftStore.remove(chatId);
        PendingAction pending = pendingStore.get(chatId);
        if(pending != null && pending.isHikeStep()){
            pendingStore.remove(chatId);
        }
    }

    // A draft expires after 30 minutes (see HikeDraftStore)
    private HikeDraft requireDraft(long chatId){
        HikeDraft draft = draftStore.get(chatId);
        if(draft == null){
            pendingStore.remove(chatId);
            throw new BusinessException("Your hike draft has expired. Tap \"Start a hike\" to begin again.");
        }
        return draft;
    }

    // --- running hike ---

    // "My hike" tapped
    public void showCurrentHike(long chatId){
        Hiker hiker = hikerService.getHikerByChatId(chatId);
        Optional<Hike> current = hikeService.findCurrentHike(hiker);
        if(current.isEmpty()){
            replies.send(chatId, "You have no hike in progress.", Menus.hikerMainMenu());
            return;
        }
        replies.send(chatId, describe(current.get()), Menus.hikeMenu(current.get()));
    }

    // "Refresh" and "Back": show the hike again in the same message
    public void showStatus(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        Hike hike = hikeService.getHikeOfHiker(idFrom(callbackQuery, "hikeStatus:"), chatId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(), describe(hike), Menus.hikeMenu(hike));
    }

    // "I'm back safe": no question asked, it must be one tap
    public void markSafe(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        Hike hike = hikeService.getHikeOfHiker(idFrom(callbackQuery, "hikeSafe:"), chatId);
        hikeService.markHikeSafe(hike.getId());   // a finished hike throws: "This hike is safe, so..."
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Welcome back! Your contacts know you are safe.", Menus.hikerMainMenu());
        notifyContacts(hike.getHiker(), hike.getHiker().getName() + " is back safe from " + hike.getRoute() + ".");
    }

    public void askExtend(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        Hike hike = hikeService.getHikeOfHiker(idFrom(callbackQuery, "hikeExtend:"), chatId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Extend by how much? Your return time and alert time both move.\n\n" + describe(hike),
                Menus.extendMenu(hike.getId()));
    }

    // data "hikeExtendBy:<hikeId>:<minutes>"
    public void extend(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        String[] parts = callbackQuery.getData().split(":");
        Hike hike = hikeService.getHikeOfHiker(Long.parseLong(parts[1]), chatId);
        Duration extra = Duration.ofMinutes(Long.parseLong(parts[2]));
        hikeService.extendHike(hike.getId(), hike.getReturnTime().plus(extra), hike.getDeadline().plus(extra));
        Hike extended = hikeService.getHike(hike.getId());
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Extended.\n\n" + describe(extended), Menus.hikeMenu(extended));
        notifyContacts(extended.getHiker(), extended.getHiker().getName() + " extended the hike "
                + extended.getRoute() + ". New alert time: " + format(extended.getDeadline()) + ".");
    }

    public void askCancel(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        Hike hike = hikeService.getHikeOfHiker(idFrom(callbackQuery, "hikeCancel:"), chatId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Cancel the hike " + hike.getRoute() + "? Your contacts will be told.",
                Menus.yesNo("hikeCancelYes:" + hike.getId(), "hikeStatus:" + hike.getId()));
    }

    public void cancel(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        Hike hike = hikeService.getHikeOfHiker(idFrom(callbackQuery, "hikeCancelYes:"), chatId);
        hikeService.cancelHike(hike.getId());
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(), "Hike cancelled.", Menus.hikerMainMenu());
        notifyContacts(hike.getHiker(), hike.getHiker().getName() + " cancelled the hike " + hike.getRoute() + ".");
    }

    // --- helpers ---

    // A contact who blocked the bot is skipped (TelegramSender logs it)
    private void notifyContacts(Hiker hiker, String text){
        for(Contact contact : contactService.getContactsForHiker(hiker)){
            replies.send(contact.getTelegramChatId(), text);
        }
    }

    private String describe(Hike hike){
        return "Route: " + hike.getRoute() + "\n"
                + "Status: " + hike.getStatus().name().toLowerCase().replace('_', ' ') + "\n"
                + "Turnaround: " + format(hike.getTurnaroundTime()) + "\n"
                + "Back by: " + format(hike.getReturnTime()) + "\n"
                + "Alert contacts at: " + format(hike.getDeadline());
    }

    private String format(Instant instant){
        return HikeTimes.format(instant, zone);
    }

    private static long idFrom(CallbackQuery callbackQuery, String prefix){
        return Long.parseLong(callbackQuery.getData().substring(prefix.length()));
    }
}
