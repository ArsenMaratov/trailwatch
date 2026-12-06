package io.github.arsenmaratov.trailwatch.model;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class Hiker extends User {
    public Hiker(long id, String name, long telegramChatId){
        super(id,name,telegramChatId);
    }
    private final List<Contact> contacts = new ArrayList<>();

    public void addContact(Contact contact){
        if (contacts.size() >= 3) {
            throw new IllegalStateException("A hiker can have at most 3 contacts");
        }
        for (Contact c : contacts) {
            if (c.getTelegramChatId() == contact.getTelegramChatId()) {
                throw new IllegalArgumentException("Contact is already added");
            }
        }
        contacts.add(contact);
    }
    public List<Contact> getContacts(){
        return Collections.unmodifiableList(this.contacts);
    }
}
