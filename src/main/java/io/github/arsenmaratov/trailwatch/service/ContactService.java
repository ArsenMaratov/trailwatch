package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hike;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.repository.ContactRepository;
import io.github.arsenmaratov.trailwatch.repository.HikeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {
    private final ContactRepository contactRepository;
    private final HikeRepository hikeRepository;
    // see trailwatch.dev-mode in application.yaml
    private final boolean devMode;

    public ContactService(ContactRepository contactRepository, HikeRepository hikeRepository,
                          @Value("${trailwatch.dev-mode:false}") boolean devMode){
        this.contactRepository = contactRepository;
        this.hikeRepository = hikeRepository;
        this.devMode = devMode;
    }
    public Contact createContact(Hiker hiker, String name, long telegramChatId){
        if(!devMode && hiker.getTelegramChatId()==telegramChatId){
            throw new BusinessException("You can't be your own contact.");
        }
        List<Contact> existing = contactRepository.findByHikerId(hiker.getId());
        if(existing.size()>=3){
            throw new BusinessException(hiker.getName() + " already has 3 contacts, that is the maximum.");
        }
        for(Contact c : existing){
            if(c.getTelegramChatId()==telegramChatId){
                throw new BusinessException("You are already a contact of " + hiker.getName() + ".");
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
                .orElseThrow(() -> new BusinessException("This contact no longer exists."));
    }
    public List<Contact> getContactsByChatId(long chatId){
        return contactRepository.findByTelegramChatId(chatId);
    }

    // Deletes one contact row. Allowed for the hiker (removes a contact)
    // and for the contact (leaves the hiker), nobody else.
    // Returns the removed contact so the caller can tell the other person.
    public Contact removeContact(long contactId, long requesterChatId){
        Contact contact = getContact(contactId);
        Hiker hiker = contact.getHiker();
        boolean isTheContact = contact.getTelegramChatId()==requesterChatId;
        boolean isTheHiker = hiker.getTelegramChatId()==requesterChatId;
        if(!isTheContact && !isTheHiker){
            throw new BusinessException("You can't remove this contact.");
        }
        boolean lastContact = contactRepository.findByHikerId(hiker.getId()).size()==1;
        if(lastContact && hikeRepository.existsByHikerIdAndStatusIn(hiker.getId(), Hike.UNFINISHED)){
            throw new BusinessException("The last contact can't be removed while " + hiker.getName() + " is on a hike.");
        }
        contactRepository.delete(contact);
        return contact;
    }
}
