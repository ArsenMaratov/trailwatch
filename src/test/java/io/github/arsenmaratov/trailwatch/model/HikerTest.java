package io.github.arsenmaratov.trailwatch.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HikerTest {

    private Hiker hiker;

    @BeforeEach
    void setUp() {
        hiker = new Hiker(1L, "Arsen", 1000L);
    }

    // helper: a contact whose id and chat id are the same number
    private Contact contact(long chatId) {
        return new Contact(chatId, "Contact " + chatId, chatId);
    }

    @Test
    void addContact_oneContact_isAdded() {
        Contact mom = contact(2001L);

        hiker.addContact(mom);

        assertEquals(1, hiker.getContacts().size());
        assertSame(mom, hiker.getContacts().get(0));
    }

    @Test
    void addContact_threeContacts_allAdded() {
        hiker.addContact(contact(2001L));
        hiker.addContact(contact(2002L));
        hiker.addContact(contact(2003L));

        assertEquals(3, hiker.getContacts().size());
    }

    @Test
    void addContact_fourthContact_throws() {
        hiker.addContact(contact(2001L));
        hiker.addContact(contact(2002L));
        hiker.addContact(contact(2003L));

        assertThrows(IllegalStateException.class, () -> hiker.addContact(contact(2004L)));
        assertEquals(3, hiker.getContacts().size());   // nothing was added
    }

    @Test
    void addContact_sameChatIdTwice_throws() {
        hiker.addContact(new Contact(1L, "Mom", 2001L));

        // different id, same chat id: proves the check compares chat ids
        assertThrows(IllegalArgumentException.class,
                () -> hiker.addContact(new Contact(2L, "Mom again", 2001L)));
        assertEquals(1, hiker.getContacts().size());
    }
}
