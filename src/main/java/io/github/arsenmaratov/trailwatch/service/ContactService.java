package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.repository.ContactRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {
    private final ContactRepository contactRepository;
    public ContactService(ContactRepository contactRepository){
        this.contactRepository = contactRepository;
    }
    public Contact createContact(Hiker hiker, String name, long telegramChatId){
        List<Contact> existing = contactRepository.findByHikerId(hiker.getId());
        if(existing.size()>=3){
            throw new IllegalStateException("A hiker can have at most 3 contacts");
        }
        for(Contact c : existing){
            if(c.getTelegramChatId()==telegramChatId){
                throw new IllegalArgumentException("Contact is already added");
            }
        }
        Contact contact = new Contact(hiker, name, telegramChatId);
        return contactRepository.save(contact);
    }

    public List<Contact> getContactsForHiker(Hiker hiker){
        return contactRepository.findByHikerId(hiker.getId());
    }
    public Contact getContact(long id){
        return contactRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("contact with id " + id + " does not exist"));
    }
}
