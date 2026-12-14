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

// Everything a hiker does in the bot: registration (name confirm), the hiker menu, removing contacts.
@Component
public class HikerFlow {
    private final HikerService hikerService;
    private final ContactService contactService;
    private final PendingStore pendingStore;
    private final BotReplies replies;

    public HikerFlow(HikerService hikerService, ContactService contactService, PendingStore pendingStore, BotReplies replies){
        this.hikerService = hikerService;
        this.contactService = contactService;
        this.pendingStore = pendingStore;
        this.replies = replies;
    }

    public boolean isRegistered(long chatId){
        return hikerService.findHikerByChatId(chatId).isPresent();
    }

    public void showMenu(long chatId){
        Hiker hiker = hikerService.getHikerByChatId(chatId);
        replies.send(chatId, "Hiker menu, " + hiker.getName(), Menus.hikerMainMenu());
    }

    // --- registration ---

    // "I am a hiker" tapped: suggest the Telegram first name
    public void askName(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        String firstName = callbackQuery.getFrom().getFirstName();
        pendingStore.put(chatId, PendingAction.WAITING_HIKER_NAME);
        pendingStore.putName(chatId, firstName);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Is your name " + firstName + "?", Menus.confirmHikerName());
    }

    // "Yes": save the hiker with the name we remembered, show the hiker menu
    public void confirmName(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        Hiker hiker = hikerService.createHiker(pendingStore.getName(chatId), chatId);
        pendingStore.remove(chatId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Registered you as hiker, " + hiker.getName() + ". Your invitation code: " + hiker.getInviteCode(),
                Menus.hikerMainMenu());
    }

    // "No": the buttons go away, the bot waits for a typed name (state stays WAITING_HIKER_NAME)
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
        replies.send(chatId, "Is your name " + name + "?", Menus.confirmHikerName());
    }

    // --- hiker menu ---

    public void sendInvitationCode(long chatId){
        Hiker hiker = hikerService.getHikerByChatId(chatId);
        replies.send(chatId,
                "Your invitation code is: " + hiker.getInviteCode() + ". Copy and send it to your contacts",
                Menus.hikerMainMenu());
    }

    // List of contacts, each with a "Remove" button
    public void sendMyContacts(long chatId){
        Hiker hiker = hikerService.getHikerByChatId(chatId);
        List<Contact> contacts = contactService.getContactsForHiker(hiker);
        if(contacts.isEmpty()){
            replies.send(chatId, "You have no contacts yet. Tap \"Invite a contact\".", Menus.hikerMainMenu());
            return;
        }
        StringBuilder text = new StringBuilder("Your contacts:");
        for(Contact contact : contacts){
            text.append("\n- ").append(contact.getName());
        }
        replies.send(chatId, text.toString(), Menus.removeContactsMenu(contacts));
    }

    // "Remove X" tapped: ask first
    public void askRemoveContact(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        long contactId = Long.parseLong(callbackQuery.getData().substring("removeContact:".length()));
        Contact contact = contactService.getContact(contactId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                "Remove " + contact.getName() + " from your contacts?",
                Menus.yesNo("removeContactYes:" + contactId, "removeContactNo"));
    }

    // "Yes": the service checks the rules and deletes, then both people are told
    public void confirmRemoveContact(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        long contactId = Long.parseLong(callbackQuery.getData().substring("removeContactYes:".length()));
        Contact removed = contactService.removeContact(contactId, chatId);
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(),
                removed.getName() + " is no longer your contact", Menus.hikerMainMenu());
        replies.send(removed.getTelegramChatId(),
                removed.getHiker().getName() + " removed you from their contacts");
    }

    public void cancelRemoveContact(CallbackQuery callbackQuery){
        long chatId = callbackQuery.getMessage().getChatId();
        replies.edit(chatId, callbackQuery.getMessage().getMessageId(), "Nothing changed", Menus.hikerMainMenu());
    }
}
