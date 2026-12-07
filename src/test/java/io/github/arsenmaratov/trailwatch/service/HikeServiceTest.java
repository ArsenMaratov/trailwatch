package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hike;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HikeServiceTest {

    private ContactService contactService;
    private HikeService hikeService;
    private Hiker hiker;

    @BeforeEach
    void setUp() {
        contactService = new ContactService();
        hikeService = new HikeService(contactService);   // pass the same ContactService in, like Spring does
        hiker = new Hiker(1L, "Arsen", 1000L);
        contactService.createContact(hiker, "Aigul", 2000L);
    }

    // a hike whose times are all in the future: not overdue
    private Hike createFutureHike() {
        Instant now = Instant.now();
        return hikeService.createHike(hiker, "Uchitel peak",
                now.plus(Duration.ofHours(1)),   // turnaround
                now.plus(Duration.ofHours(2)),   // return
                now.plus(Duration.ofHours(3)));  // deadline
    }

    // a hike whose deadline already passed: overdue
    private Hike createPastDeadlineHike() {
        Instant now = Instant.now();
        return hikeService.createHike(hiker, "Ratsek hut",
                now.minus(Duration.ofHours(3)),
                now.minus(Duration.ofHours(2)),
                now.minus(Duration.ofHours(1)));
    }

    @Test
    void createHike_validTimes_createsActiveStoredHike() {
        Hike hike = createFutureHike();

        assertEquals(Hike.Status.ACTIVE, hike.getStatus());
        assertSame(hike, hikeService.getHike(hike.getId()));
    }

    @Test
    void createHike_hikerWithoutContacts_throws() {
        Hiker noContacts = new Hiker(2L, "Bek", 3000L);
        Instant now = Instant.now();

        assertThrows(IllegalStateException.class, () -> hikeService.createHike(noContacts, "Uchitel peak",
                now.plus(Duration.ofHours(1)),
                now.plus(Duration.ofHours(2)),
                now.plus(Duration.ofHours(3))));
    }

    @Test
    void getHike_existingId_returnsSameHike() {
        Hike hike = createFutureHike();

        assertSame(hike, hikeService.getHike(hike.getId()));
    }

    @Test
    void getHike_unknownId_throws() {
        assertThrows(IllegalArgumentException.class, () -> hikeService.getHike(99L));
    }

    @Test
    void markHikeSafe_existingHike_storedHikeBecomesSafe() {
        Hike hike = createFutureHike();

        hikeService.markHikeSafe(hike.getId());

        assertEquals(Hike.Status.SAFE, hikeService.getHike(hike.getId()).getStatus());
    }

    @Test
    void getAllOverdue_oneOverdueOneNot_returnsOnlyOverdue() {
        Hike overdue = createPastDeadlineHike();
        createFutureHike();

        List<Hike> result = hikeService.getAllOverdue();

        assertEquals(1, result.size());
        assertSame(overdue, result.get(0));
    }
}
