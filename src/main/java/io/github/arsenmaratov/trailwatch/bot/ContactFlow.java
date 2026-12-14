package io.github.arsenmaratov.trailwatch.bot;

import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.model.User;
import io.github.arsenmaratov.trailwatch.service.ContactService;
import io.github.arsenmaratov.trailwatch.service.HikerService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.util.List;

// Everything a contact does in the bot: name confirm, joining a hiker by code, the contact menu, leaving.
// Joining order: confirm name -> send invitation code -> confirm hiker -> saved.
@Component
public class ContactFlow {
    private final HikerService hikerService;
    private final ContactService contactService;
    private final PendingStore pendingStore;
    private final BotReplies replies;

    public ContactFlow(HikerService hikerService, ContactService contactService, PendingStore pendingStore, BotReplies replies){
        this.hikerService = hikerService;
        this.contactService = contactService;
        this.pendingStore = pendingStore;
        this.replies = replies;
    }

    public boolean isRegistered(long chatId){
        return !contactService.getContactsByChatId(chatId).isEmpty();
    }

    public void showMenu(long chatId){
        replies.send(chatId, "Contact menu", Menus.contactMainMenu());
    }

    // --- joining a hiker ---

    // "I am a contact" tapped: suggest the Telegram first name
    public void askName(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        String firstName = callbackQuery.getFrom().getFirstName();
        pendingStore.put(chatId, PendingAction.WAITING_CONTACT_NAME);
        pendingStore.putName(chatId, firstName);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Is your name " + firstName + "?", Menus.confirmContactName());
    }

    // "Yes": keep the name until the contact is saved, now ask for the code
    public void confirmName(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        pendingStore.put(chatId, PendingAction.WAITING_HIKER_INVITE_CODE);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Thanks, " + pendingStore.getName(chatId) + ". Please send the hiker's invitation code");
    }

    // "No": the buttons go away, the bot waits for a typed name (state stays WAITING_CONTACT_NAME)
    public void rejectName(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(), "Please send your name");
    }

    // Typed name arrived: remember it and ask again with the same Yes/No buttons
    public void handleTypedName(Message message){
        long chatId = message.getChatId();
        String name = message.getText().trim();
        User.checkName(name);   // too long or empty: the router shows why, the bot keeps waiting
        pendingStore.putName(chatId, name);
        replies.send(chatId, "Is your name " + name + "?", Menus.confirmContactName());
    }

    // Typed invitation code arrived: find the hiker and ask "Is your hiker X?"
    // A wrong code throws BusinessException: the router shows "Invalid invitation code..."
    // and the bot keeps waiting for a code.
    public void handleHikerInviteCode(Message message){
        long chatId = message.getChatId();
        Hiker hiker = hikerService.getHikerByInviteCode(message.getText().trim());
        replies.send(chatId, "Is your hiker " + hiker.getName() + "?", Menus.confirmHiker(hiker.getId()));
    }

    // "Yes, that's my hiker": save the contact with the confirmed name, tell both people
    public void yesHikerCode(CallbackQuery callbackQuery){
        long hikerId = Long.parseLong(callbackQuery.getData().substring("yesHikerCode:".length()));
        Hiker hiker = hikerService.getHiker(hikerId);
        // contact's telegram chat id
        long chatId = callbackQuery.getMessage().getChatId();
        String contactName = pendingStore.getName(chatId);
        contactService.createContact(hiker, contactName, chatId);
        pendingStore.remove(chatId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Registered you as " + hiker.getName() + "'s contact", Menus.contactMainMenu());
        replies.send(hiker.getTelegramChatId(), contactName + " is now your contact");
    }

    // "No, wrong hiker": the buttons go away, still waiting for a code
    public void noHikerCode(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(), "Please send the hiker's invitation code");
    }

    // --- contact menu ---

    public void sendMyHikers(long chatId){
        List<Contact> rows = contactService.getContactsByChatId(chatId);
        if(rows.isEmpty()){
            replies.send(chatId, "You are not a contact of anyone yet.", Menus.contactMainMenu());
            return;
        }
        StringBuilder text = new StringBuilder("You are a contact of:");
        for(Contact row : rows){
            text.append("\n- ").append(row.getHiker().getName());
        }
        replies.send(chatId, text.toString(), Menus.contactMainMenu());
    }

    // "Leave a hiker" tapped: one button per hiker
    public void askWhichHikerToLeave(long chatId){
        List<Contact> rows = contactService.getContactsByChatId(chatId);
        if(rows.isEmpty()){
            replies.send(chatId, "You are not a contact of anyone yet.", Menus.contactMainMenu());
            return;
        }
        replies.send(chatId, "Which hiker do you want to leave?", Menus.leaveHikersMenu(rows));
    }

    // "Leave X" tapped: ask first
    public void askLeave(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        long contactId = Long.parseLong(callbackQuery.getData().substring("leave:".length()));
        Contact row = contactService.getContact(contactId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Stop being " + row.getHiker().getName() + "'s contact?",
                Menus.yesNo("leaveYes:" + contactId, "leaveNo"));
    }

    // "Yes": the service checks the rules and deletes, then both people are told
    public void confirmLeave(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        long contactId = Long.parseLong(callbackQuery.getData().substring("leaveYes:".length()));
        Contact removed = contactService.removeContact(contactId, chatId);
        Hiker hiker = removed.getHiker();
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "You are no longer " + hiker.getName() + "'s contact", Menus.contactMainMenu());
        replies.send(hiker.getTelegramChatId(), removed.getName() + " is no longer your contact");
    }

    public void cancelLeave(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(), "Nothing changed", Menus.contactMainMenu());
    }

    // Placeholder until the web page exists (Day 5)
    public void sendHikeLink(long chatId){
        replies.send(chatId, "The hike link will be sent soon", Menus.contactMainMenu());
    }
}
