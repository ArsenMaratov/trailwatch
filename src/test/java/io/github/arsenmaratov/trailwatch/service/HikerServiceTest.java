package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Contact;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HikerServiceTest {

    private ContactService contactService;
    private HikerService hikerService;

    @BeforeEach
    void setUp() {
        contactService = new ContactService();
        hikerService = new HikerService(contactService);   // pass the same ContactService in, like Spring does
    }

    @Test
    void getHiker_existingId_returnsSameHiker() {
        Hiker arsen = hikerService.createHiker("Arsen", 1000L);

        assertSame(arsen, hikerService.getHiker(arsen.getId()));
    }

    @Test
    void getHiker_unknownId_throws() {
        assertThrows(IllegalArgumentException.class, () -> hikerService.getHiker(99L));
    }

    // note: addContactToHiker takes (contactId, hikerId), in that order

    @Test
    void addContactToHiker_validIds_addsContact() {
        Hiker arsen = hikerService.createHiker("Arsen", 1000L);
        Contact mom = contactService.createContact("Mom", 2001L);

        hikerService.addContactToHiker(mom.getId(), arsen.getId());

        assertEquals(1, arsen.getContacts().size());
        assertSame(mom, arsen.getContacts().get(0));
    }

    @Test
    void addContactToHiker_unknownHikerId_throws() {
        Contact mom = contactService.createContact("Mom", 2001L);

        assertThrows(IllegalArgumentException.class,
                () -> hikerService.addContactToHiker(mom.getId(), 99L));
    }

    @Test
    void addContactToHiker_unknownContactId_throws() {
        Hiker arsen = hikerService.createHiker("Arsen", 1000L);

        assertThrows(IllegalArgumentException.class,
                () -> hikerService.addContactToHiker(99L, arsen.getId()));
        assertEquals(0, arsen.getContacts().size());
    }
}
