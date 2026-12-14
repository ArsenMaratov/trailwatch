package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class ContactServiceTest {

    @Autowired
    private ContactService contactService;

    @Autowired
    private HikerService hikerService;

    @Autowired
    private HikeService hikeService;

    private Hiker hiker;

    @BeforeEach
    void setUp() {
        hiker = hikerService.createHiker("Arsen", 1000L);
    }

    @Test
    void createContact_validData_savesWithGeneratedId() {
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);

        assertNotNull(mom.getId());
        assertEquals("Mom", contactService.getContact(mom.getId()).getName());
        assertEquals(2001L, contactService.getContact(mom.getId()).getTelegramChatId());
    }

    @Test
    void getContact_unknownId_throws() {
        assertThrows(BusinessException.class, () -> contactService.getContact(-1L));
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

        assertThrows(BusinessException.class,
                () -> contactService.createContact(hiker, "Contact 4", 2004L));
        assertEquals(3, contactService.getContactsForHiker(hiker).size());   // nothing was added
    }

    @Test
    void createContact_sameChatIdTwice_throws() {
        contactService.createContact(hiker, "Mom", 2001L);

        assertThrows(BusinessException.class,
                () -> contactService.createContact(hiker, "Mom again", 2001L));
        assertEquals(1, contactService.getContactsForHiker(hiker).size());
    }

    @Test
    void createContact_sameChatIdForDifferentHikers_isAllowed() {
        Hiker bek = hikerService.createHiker("Bek", 3000L);
        contactService.createContact(hiker, "Mom", 2001L);

        // the same person can guard two hikers: one contact row per hiker
        Contact momForBek = contactService.createContact(bek, "Mom", 2001L);

        assertSame(bek, momForBek.getHiker());
        assertEquals(1, contactService.getContactsForHiker(bek).size());
    }

    @Test
    void getContactsForHiker_twoHikers_returnsOnlyOwnContacts() {
        Hiker bek = hikerService.createHiker("Bek", 3000L);
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);
        Contact dad = contactService.createContact(bek, "Dad", 2002L);

        List<Contact> arsenContacts = contactService.getContactsForHiker(hiker);
        List<Contact> bekContacts = contactService.getContactsForHiker(bek);

        assertEquals(1, arsenContacts.size());
        assertSame(mom, arsenContacts.get(0));
        assertEquals(1, bekContacts.size());
        assertSame(dad, bekContacts.get(0));
    }

    @Test
    void createContact_hikerAsOwnContact_throws() {
        assertThrows(BusinessException.class,
                () -> contactService.createContact(hiker, "Me", 1000L));
    }

    @Test
    void removeContact_byHiker_deletesRow() {
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);

        contactService.removeContact(mom.getId(), 1000L);   // 1000 = the hiker's chat

        assertEquals(0, contactService.getContactsForHiker(hiker).size());
    }

    @Test
    void removeContact_byContactItself_deletesRow() {
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);

        contactService.removeContact(mom.getId(), 2001L);   // mom leaves

        assertEquals(0, contactService.getContactsForHiker(hiker).size());
    }

    @Test
    void removeContact_byStranger_throws() {
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);

        assertThrows(BusinessException.class, () -> contactService.removeContact(mom.getId(), 9999L));
        assertEquals(1, contactService.getContactsForHiker(hiker).size());
    }

    @Test
    void removeContact_lastContactDuringActiveHike_throws() {
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);
        Instant now = Instant.now();
        hikeService.createHike(hiker, "Uchitel peak",
                now.plus(Duration.ofHours(1)), now.plus(Duration.ofHours(2)), now.plus(Duration.ofHours(3)));

        assertThrows(BusinessException.class, () -> contactService.removeContact(mom.getId(), 1000L));
        assertEquals(1, contactService.getContactsForHiker(hiker).size());
    }

    @Test
    void removeContact_notLastContactDuringActiveHike_isAllowed() {
        Contact mom = contactService.createContact(hiker, "Mom", 2001L);
        contactService.createContact(hiker, "Dad", 2002L);
        Instant now = Instant.now();
        hikeService.createHike(hiker, "Uchitel peak",
                now.plus(Duration.ofHours(1)), now.plus(Duration.ofHours(2)), now.plus(Duration.ofHours(3)));

        contactService.removeContact(mom.getId(), 1000L);

        assertEquals(1, contactService.getContactsForHiker(hiker).size());
    }
}
