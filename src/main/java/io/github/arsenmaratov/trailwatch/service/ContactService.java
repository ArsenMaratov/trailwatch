package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Contact;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ContactService {
    private final Map<Long, Contact> contacts = new HashMap<>();

    public Contact createContact(String name, long telegramChatId){
        long id = contacts.size()+1;
        Contact contact= new Contact(id,name,telegramChatId);
        contacts.put(id,contact);
        return contact;
    }
    public Contact getContact(long id){
        Contact contact = contacts.get(id);
        if(contact==null){
            throw new IllegalArgumentException("contact with id " + id + " does not exist");
        }
        return contact;
    }
}
