package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class HikerService {
    private final Map<Long,Hiker> hikers = new HashMap<>();
    private final ContactService contactService;

    public HikerService(ContactService contactService) {
        this.contactService = contactService;
    }

    public Hiker createHiker(String name, long telegramChatid){
        long id = hikers.size()+1;
        Hiker hiker = new Hiker(id,name, telegramChatid);
        hikers.put(id,hiker);
        return hiker;
    }

    public void addContactToHiker(long contactId, long hikerId){
        Contact contact = contactService.getContact(contactId);
        Hiker hiker = getHiker(hikerId);
        hiker.addContact(contact);
    }
    public Hiker getHiker(long id){
        Hiker hiker = hikers.get(id);
        if(hiker==null){
            throw new IllegalArgumentException("hiker with id " + id + " does not exist");
        }
        return hiker;
    }

}
