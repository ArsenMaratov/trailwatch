package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ContactService {
    private final Map<Long, Contact> contacts = new HashMap<>();

    public Contact createContact(Hiker hiker, String name, long telegramChatId){
        List<Contact> existing = getContactsForHiker(hiker);
        if(existing.size()>=3){
            throw new IllegalStateException("A hiker can have at most 3 contacts");
        }
        for(Contact c : existing){
            if(c.getTelegramChatId()==telegramChatId){
                throw new IllegalArgumentException("Contact is already added");
            }
        }
        long id = contacts.size()+1;
        Contact contact= new Contact(hiker,id,name,telegramChatId);
        contacts.put(id,contact);
        return contact;
    }

    public List<Contact> getContactsForHiker(Hiker hiker){
        List<Contact> result = new ArrayList<>();
        long hikerId = hiker.getId();

        for(Contact contact:contacts.values()){
            if(contact.getHiker().getId()==hikerId){
                result.add(contact);
            }
        }
        return result;
    }
    public Contact getContact(long id){
        Contact contact = contacts.get(id);
        if(contact==null){
            throw new IllegalArgumentException("contact with id " + id + " does not exist");
        }
        return contact;
    }
}
