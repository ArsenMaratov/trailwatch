package io.github.arsenmaratov.trailwatch.bot;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;

// Entry point for every update. It only decides which flow handles it,
// and it is the one place where errors are caught (the flows never catch).
@Component
public class TrailWatchBot implements LongPollingSingleThreadUpdateConsumer {
    private static final Logger log = LoggerFactory.getLogger(TrailWatchBot.class);
    private static final String BACKEND_ERROR = "Something went wrong on our side. Please try again later.";
    private static final String HELP_TEXT = """
            TrailWatch alerts your emergency contacts if you don't come back from a hike in time.

            Hiker: register, invite up to 3 contacts with your invitation code, then start a hike.
            During the hike: tap "I'm back safe" when you are down, or "Extend" if you are late.
            Contact: register with your hiker's invitation code. You get an alert if they are late.

            /start opens your menu.""";
    private static final String OUTDATED = "This button is outdated. Send /start to begin again.";

    private final HikerFlow hikerFlow;
    private final ContactFlow contactFlow;
    private final HikeFlow hikeFlow;
    private final BotReplies replies;
    private final PendingStore pendingStore;
    // see trailwatch.dev-mode in application.yaml
    private final boolean devMode;

    public TrailWatchBot(HikerFlow hikerFlow, ContactFlow contactFlow, HikeFlow hikeFlow, BotReplies replies,
                         PendingStore pendingStore, @Value("${trailwatch.dev-mode:false}") boolean devMode){
        this.hikerFlow = hikerFlow;
        this.contactFlow = contactFlow;
        this.hikeFlow = hikeFlow;
        this.replies = replies;
        this.pendingStore = pendingStore;
        this.devMode = devMode;
    }

    @Override
    public void consume(Update update) {
        try {
            if(update.hasMessage() && update.getMessage().hasText()){
                messageHandler(update.getMessage());
            }
            else if(update.hasCallbackQuery()){
                callbackQueryHandler(update.getCallbackQuery());
            }
        }
        catch (BusinessException e) {
            // a rule was broken: tell the user why. Pending state is kept, so they can just try again.
            log.info("Rule broken in chat {}: {}", chatIdOf(update), e.getMessage());
            reply(update, e.getMessage());
        }
        catch (Exception e) {
            // database down, a bug, ...: the user gets a generic message, we get the stack trace
            log.error("Failed to handle update {}", update.getUpdateId(), e);
            reply(update, BACKEND_ERROR);
        }
    }

    private void reply(Update update, String text){
        Long chatId = chatIdOf(update);
        if(chatId != null){
            replies.send(chatId, text);
        }
    }

    // where to answer: the chat of the message, or of the message that held the tapped button
    private Long chatIdOf(Update update){
        if(update.hasMessage()){
            return update.getMessage().getChatId();
        }
        if(update.hasCallbackQuery()){
            return update.getCallbackQuery().getMessage().getChatId();
        }
        return null;
    }

    // Typed text: commands, or an answer to a question the bot asked (see PendingStore)
    private void messageHandler(Message message){
        long chatId = message.getChatId();
        String text = message.getText();

        if(text.equals("/start")) {
            hikeFlow.discardDraft(chatId);
            pendingStore.remove(chatId);
            start(chatId);
        }
        else if(text.equals("/help")) {
            replies.send(chatId, HELP_TEXT);
        }
        else if(pendingStore.get(chatId) == PendingAction.WAITING_HIKER_NAME){
            hikerFlow.handleTypedName(message);
        }
        else if(pendingStore.get(chatId) == PendingAction.WAITING_CONTACT_NAME){
            contactFlow.handleTypedName(message);
        }
        else if(pendingStore.get(chatId) == PendingAction.WAITING_HIKER_INVITE_CODE){
            contactFlow.handleHikerInviteCode(message);
        }
        else if(pendingStore.get(chatId) != null && pendingStore.get(chatId).isHikeStep()){
            hikeFlow.handleTypedStep(message);
        }
        else {
            replies.send(chatId, "Please use the buttons, or send /start to open your menu.");
        }
    }

    // Known users get their menu(s). New users (and dev mode) get the role choice.
    private void start(long chatId){
        boolean known = false;
        if(hikerFlow.isRegistered(chatId)){
            hikerFlow.showMenu(chatId);
            known = true;
        }
        if(contactFlow.isRegistered(chatId)){
            contactFlow.showMenu(chatId);
            known = true;
        }
        if(!known){
            replies.send(chatId, "Welcome to TrailWatch. Please choose your role", Menus.mainMenu());
        }
        else if(devMode){
            replies.send(chatId, "Dev mode: you can register again", Menus.mainMenu());
        }
    }

    // Every tap is answered once, even when the handler throws (finally):
    // no popup if it was handled, an "outdated" popup if the button doesn't fit the state
    private void callbackQueryHandler(CallbackQuery callbackQuery){
        boolean outdated = false;
        try {
            outdated = !routeTap(callbackQuery);
        }
        finally {
            replies.answerTap(callbackQuery.getId(), outdated ? OUTDATED : null);
        }
    }

    // Returns false when the button doesn't fit the chat's current state (an old message)
    private boolean routeTap(CallbackQuery callbackQuery){
        String data = callbackQuery.getData();
        long chatId = callbackQuery.getMessage().getChatId();
        PendingAction pending = pendingStore.get(chatId);

        // registration choice
        if(data.equals("hiker")) {
            if(!devMode && hikerFlow.isRegistered(chatId)) return false;
            hikerFlow.askName(callbackQuery);
            return true;
        }
        if(data.equals("contact")) {
            contactFlow.askName(callbackQuery);
            return true;
        }

        // hiker registration steps: only while the bot waits for the hiker's name
        if(data.equals("yesHikerName") || data.equals("noHikerName")) {
            if(pending != PendingAction.WAITING_HIKER_NAME) return false;
            if(data.equals("yesHikerName")) hikerFlow.confirmName(callbackQuery);
            else hikerFlow.rejectName(callbackQuery);
            return true;
        }

        // contact registration steps: only while the bot waits for that step
        if(data.equals("yesContactName") || data.equals("noContactName")) {
            if(pending != PendingAction.WAITING_CONTACT_NAME) return false;
            if(data.equals("yesContactName")) contactFlow.confirmName(callbackQuery);
            else contactFlow.rejectName(callbackQuery);
            return true;
        }
        if(data.startsWith("yesHikerCode:") || data.equals("noHikerCode")) {
            if(pending != PendingAction.WAITING_HIKER_INVITE_CODE) return false;
            if(data.startsWith("yesHikerCode:")) contactFlow.yesHikerCode(callbackQuery);
            else contactFlow.noHikerCode(callbackQuery);
            return true;
        }

        // hiker menu: menus always work, they look the hiker up by chat id
        if(data.equals("inviteContact")) { hikerFlow.sendInvitationCode(chatId); return true; }
        if(data.equals("myContacts"))    { hikerFlow.sendMyContacts(chatId); return true; }
        if(data.equals("startHike"))     { hikeFlow.startDraft(chatId); return true; }
        if(data.equals("myHike"))        { hikeFlow.showCurrentHike(chatId); return true; }
        if(data.startsWith("removeContact:"))    { hikerFlow.askRemoveContact(callbackQuery); return true; }
        if(data.startsWith("removeContactYes:")) { hikerFlow.confirmRemoveContact(callbackQuery); return true; }
        if(data.equals("removeContactNo"))       { hikerFlow.cancelRemoveContact(callbackQuery); return true; }

        // new hike: only while the bot waits for that step
        if(data.startsWith("hikeDeadline:")) {
            if(pending != PendingAction.WAITING_HIKE_DEADLINE) return false;
            hikeFlow.chooseDeadline(callbackQuery);
            return true;
        }
        if(data.equals("hikeConfirmYes") || data.equals("hikeConfirmNo")) {
            if(pending != PendingAction.WAITING_HIKE_CONFIRM) return false;
            if(data.equals("hikeConfirmYes")) hikeFlow.confirmDraft(callbackQuery);
            else hikeFlow.cancelDraft(callbackQuery);
            return true;
        }

        // running hike: the hike id is in the data, HikeService checks it is this hiker's hike
        // and the Hike model refuses actions that don't fit its status
        if(data.startsWith("hikeStatus:"))    { hikeFlow.showStatus(callbackQuery); return true; }
        if(data.startsWith("hikeSafe:"))      { hikeFlow.markSafe(callbackQuery); return true; }
        if(data.startsWith("hikeExtend:"))    { hikeFlow.askExtend(callbackQuery); return true; }
        if(data.startsWith("hikeExtendBy:"))  { hikeFlow.extend(callbackQuery); return true; }
        if(data.startsWith("hikeCancel:"))    { hikeFlow.askCancel(callbackQuery); return true; }
        if(data.startsWith("hikeCancelYes:")) { hikeFlow.cancel(callbackQuery); return true; }

        // contact menu
        if(data.equals("myHikers"))     { contactFlow.sendMyHikers(chatId); return true; }
        if(data.equals("leaveContact")) { contactFlow.askWhichHikerToLeave(chatId); return true; }
        if(data.equals("hikeLink"))     { contactFlow.sendHikeLink(chatId); return true; }
        if(data.startsWith("leave:"))    { contactFlow.askLeave(callbackQuery); return true; }
        if(data.startsWith("leaveYes:")) { contactFlow.confirmLeave(callbackQuery); return true; }
        if(data.equals("leaveNo"))       { contactFlow.cancelLeave(callbackQuery); return true; }

        return false;
    }
}
