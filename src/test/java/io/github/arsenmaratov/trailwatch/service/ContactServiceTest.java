package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContactServiceTest {

    private ContactService contactService;
    private Hiker hiker;

    @BeforeEach
    void setUp() {
        contactService = new ContactService();
        hiker = new Hiker(1L, "Arsen", 1000L);
    }

    @Test
    void getContact_existingId_returnsSameContact() {
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);

        assertSame(mom, contactService.getContact(mom.getId()));
    }

    @Test
    void getContact_unknownId_throws() {
        assertThrows(IllegalArgumentException.class, () -> contactService.getContact(99L));
    }

    // moved from HikerTest: the max 3 and duplicate rules now live in createContact

    @Test
    void createContact_oneContact_isLinkedToHiker() {
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);

        assertSame(hiker, mom.getHiker());
        assertEquals(1, contactService.getContactsForHiker(hiker).size());
    }

    @Test
    void createContact_threeContacts_allCreated() {
        contactService.createContact(hiker, "Contact 1", 2001L);
        contactService.createContact(hiker, "Contact 2", 2002L);
        contactService.createContact(hiker, "Contact 3", 2003L);

        assertEquals(3, contactService.getContactsForHiker(hiker).size());
    }

    @Test
    void createContact_fourthContact_throws() {
        contactService.createContact(hiker, "Contact 1", 2001L);
        contactService.createContact(hiker, "Contact 2", 2002L);
        contactService.createContact(hiker, "Contact 3", 2003L);

        assertThrows(IllegalStateException.class,
                () -> contactService.createContact(hiker, "Contact 4", 2004L));
        assertEquals(3, contactService.getContactsForHiker(hiker).size());   // nothing was added
    }

    @Test
    void createContact_sameChatIdTwice_throws() {
        contactService.createContact(hiker, "Mom", 2001L);

        assertThrows(IllegalArgumentException.class,
                () -> contactService.createContact(hiker, "Mom again", 2001L));
        assertEquals(1, contactService.getContactsForHiker(hiker).size());
    }

    @Test
    void createContact_sameChatIdForDifferentHikers_isAllowed() {
        Hiker bek = new Hiker(2L, "Bek", 3000L);
        contactService.createContact(hiker, "Mom", 2001L);

        // the same person can guard two hikers: one contact row per hiker
        Contact momForBek = contactService.createContact(bek, "Mom", 2001L);

        assertSame(bek, momForBek.getHiker());
        assertEquals(1, contactService.getContactsForHiker(bek).size());
    }

    @Test
    void getContactsForHiker_twoHikers_returnsOnlyOwnContacts() {
        Hiker bek = new Hiker(2L, "Bek", 3000L);
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);
        Contact dad = contactService.createContact(bek, "Dad", 2002L);

        List<Contact> arsenContacts = contactService.getContactsForHiker(hiker);
        List<Contact> bekContacts = contactService.getContactsForHiker(bek);

        assertEquals(1, arsenContacts.size());
        assertSame(mom, arsenContacts.get(0));
        assertEquals(1, bekContacts.size());
        assertSame(dad, bekContacts.get(0));
    }
}
