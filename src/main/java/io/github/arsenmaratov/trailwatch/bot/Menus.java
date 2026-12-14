package io.github.arsenmaratov.trailwatch.bot;

import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hike;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.ArrayList;
import java.util.List;

// All keyboards of the bot. The callback data of each button is what TrailWatchBot routes on.
public class Menus {
    public static InlineKeyboardMarkup mainMenu(){
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(
                        button("I am a hiker", "hiker"),
                        button("I am a contact", "contact")))
                .build();
    }

    public static InlineKeyboardMarkup hikerMainMenu() {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(
                        button("Invite a contact", "inviteContact"),
                        button("My contacts", "myContacts")))
                .keyboardRow(new InlineKeyboardRow(
                        button("Start a hike", "startHike"),
                        button("My hike", "myHike")))
                .build();
    }

    public static InlineKeyboardMarkup contactMainMenu() {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(
                        button("My hikers", "myHikers"),
                        button("Leave a hiker", "leaveContact")))
                .keyboardRow(new InlineKeyboardRow(
                        button("Hike link", "hikeLink")))
                .build();
    }

    // "Is your hiker X?" Yes carries the hiker id
    public static InlineKeyboardMarkup confirmHiker(long hikerId) {
        return yesNo("yesHikerCode:" + hikerId, "noHikerCode");
    }

    public static InlineKeyboardMarkup confirmHikerName() {
        return yesNo("yesHikerName", "noHikerName");
    }

    public static InlineKeyboardMarkup confirmContactName() {
        return yesNo("yesContactName", "noContactName");
    }

    // Hiker's "My contacts": one "Remove X" button per contact
    public static InlineKeyboardMarkup removeContactsMenu(List<Contact> contacts) {
        List<InlineKeyboardRow> rows = new ArrayList<>();
        for(Contact contact : contacts){
            rows.add(new InlineKeyboardRow(button("Remove " + contact.getName(), "removeContact:" + contact.getId())));
        }
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    // Contact's "Leave a hiker": one "Leave X" button per hiker (the data is the contact row id)
    public static InlineKeyboardMarkup leaveHikersMenu(List<Contact> contactRows) {
        List<InlineKeyboardRow> rows = new ArrayList<>();
        for(Contact row : contactRows){
            rows.add(new InlineKeyboardRow(button("Leave " + row.getHiker().getName(), "leave:" + row.getId())));
        }
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    // Hike step 4: quick choices for the alert time, counted from the return time
    public static InlineKeyboardMarkup deadlineMenu() {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(
                        button("+1 h", "hikeDeadline:60"),
                        button("+2 h", "hikeDeadline:120"),
                        button("+3 h", "hikeDeadline:180")))
                .build();
    }

    // Under a running hike. An active hike can be extended or cancelled,
    // an overdue one (or one with a rescue going on) can only be ended with "I'm back safe".
    public static InlineKeyboardMarkup hikeMenu(Hike hike) {
        long id = hike.getId();
        InlineKeyboardRow first = new InlineKeyboardRow(
                button("I'm back safe", "hikeSafe:" + id),
                button("Refresh", "hikeStatus:" + id));
        if(hike.getStatus() != Hike.Status.ACTIVE){
            return InlineKeyboardMarkup.builder().keyboardRow(first).build();
        }
        return InlineKeyboardMarkup.builder()
                .keyboardRow(first)
                .keyboardRow(new InlineKeyboardRow(
                        button("Extend", "hikeExtend:" + id),
                        button("Cancel hike", "hikeCancel:" + id)))
                .build();
    }

    // Extend: return time and alert time both move by the same amount
    public static InlineKeyboardMarkup extendMenu(long hikeId) {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(
                        button("+30 min", "hikeExtendBy:" + hikeId + ":30"),
                        button("+1 h", "hikeExtendBy:" + hikeId + ":60"),
                        button("+2 h", "hikeExtendBy:" + hikeId + ":120")))
                .keyboardRow(new InlineKeyboardRow(
                        button("Back", "hikeStatus:" + hikeId)))
                .build();
    }

    // Any Yes/No question: each caller picks its own data
    public static InlineKeyboardMarkup yesNo(String yesData, String noData) {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(
                        button("Yes", yesData),
                        button("No", noData)))
                .build();
    }

    private static InlineKeyboardButton button(String text, String data) {
        return InlineKeyboardButton.builder().text(text).callbackData(data).build();
    }
}
