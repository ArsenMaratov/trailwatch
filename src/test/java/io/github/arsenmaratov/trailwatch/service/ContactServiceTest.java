package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Contact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContactServiceTest {

    private ContactService contactService;

    @BeforeEach
    void setUp() {
        contactService = new ContactService();
    }

    @Test
    void getContact_existingId_returnsSameContact() {
        Contact mom = contactService.createContact("Mom", 2001L);

        assertSame(mom, contactService.getContact(mom.getId()));
    }

    @Test
    void getContact_unknownId_throws() {
        assertThrows(IllegalArgumentException.class, () -> contactService.getContact(99L));
    }
}
