package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import io.github.arsenmaratov.trailwatch.model.Hike;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.repository.HikeRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class HikeServiceTest {

    @Autowired
    private HikeService hikeService;

    @Autowired
    private ContactService contactService;

    @Autowired
    private HikerService hikerService;

    // used to save a hike that is already past its deadline: createHike refuses those
    @Autowired
    private HikeRepository hikeRepository;

    // lets a test empty Hibernate's memory, so the next read really goes to Postgres
    @Autowired
    private EntityManager entityManager;

    private Hiker hiker;

    @BeforeEach
    void setUp() {
        hiker = hikerService.createHiker("Arsen", 1000L);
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

    // a hike whose deadline already passed: overdue (saved directly, because createHike refuses past times)
    private Hike createPastDeadlineHike() {
        Instant now = Instant.now();
        Hike hike = new Hike(hiker, "Ratsek hut",
                now.minus(Duration.ofHours(4)),   // start
                now.minus(Duration.ofHours(3)),   // turnaround
                now.minus(Duration.ofHours(2)),   // return
                now.minus(Duration.ofHours(1)));  // deadline
        return hikeRepository.save(hike);
    }

    // write pending changes to Postgres, then forget all loaded objects
    private void saveAndClearMemory() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void createHike_validTimes_savesActiveHike() {
        Hike hike = createFutureHike();
        saveAndClearMemory();

        Hike fromDb = hikeService.getHike(hike.getId());
        assertNotNull(hike.getId());
        assertEquals(Hike.Status.ACTIVE, fromDb.getStatus());
        assertEquals("Uchitel peak", fromDb.getRoute());
        assertEquals(hiker.getId(), fromDb.getHiker().getId());
    }

    @Test
    void createHike_hikerWithoutContacts_throws() {
        Hiker noContacts = hikerService.createHiker("Bek", 3000L);
        Instant now = Instant.now();

        assertThrows(BusinessException.class, () -> hikeService.createHike(noContacts, "Uchitel peak",
                now.plus(Duration.ofHours(1)),
                now.plus(Duration.ofHours(2)),
                now.plus(Duration.ofHours(3))));
    }

    @Test
    void createHike_turnaroundInThePast_throws() {
        Instant now = Instant.now();

        assertThrows(BusinessException.class, () -> hikeService.createHike(hiker, "Uchitel peak",
                now.minus(Duration.ofHours(1)),
                now.plus(Duration.ofHours(2)),
                now.plus(Duration.ofHours(3))));
    }

    @Test
    void createHike_deadlineInThePast_throws() {
        Instant now = Instant.now();

        assertThrows(BusinessException.class, () -> hikeService.createHike(hiker, "Uchitel peak",
                now.minus(Duration.ofHours(3)),   // turnaround
                now.minus(Duration.ofHours(2)),   // return
                now.minus(Duration.ofHours(1)))); // deadline
    }

    @Test
    void getHike_unknownId_throws() {
        assertThrows(BusinessException.class, () -> hikeService.getHike(-1L));
    }

    @Test
    void markHikeSafe_existingHike_statusSavedInDatabase() {
        Hike hike = createFutureHike();

        hikeService.markHikeSafe(hike.getId());
        saveAndClearMemory();

        assertEquals(Hike.Status.SAFE, hikeService.getHike(hike.getId()).getStatus());
    }

    @Test
    void getAllOverdue_oneOverdueOneNot_returnsOnlyOverdue() {
        Hike overdue = createPastDeadlineHike();
        // a second hiker, because one hiker can't have two hikes going on at once
        Hiker bek = hikerService.createHiker("Bek", 3000L);
        contactService.createContact(bek, "Aigul", 2000L);
        Instant now = Instant.now();
        Hike future = hikeService.createHike(bek, "Uchitel peak",
                now.plus(Duration.ofHours(1)), now.plus(Duration.ofHours(2)), now.plus(Duration.ofHours(3)));

        List<Long> overdueIds = hikeService.getAllOverdue().stream().map(Hike::getId).toList();

        assertTrue(overdueIds.contains(overdue.getId()));
        assertFalse(overdueIds.contains(future.getId()));
    }

    @Test
    void createHike_secondHikeWhileFirstIsActive_throws() {
        createFutureHike();

        assertThrows(BusinessException.class, this::createFutureHike);
    }

    @Test
    void createHike_afterFirstHikeIsSafe_isAllowed() {
        Hike first = createFutureHike();
        hikeService.markHikeSafe(first.getId());

        Hike second = createFutureHike();

        assertEquals(Hike.Status.ACTIVE, second.getStatus());
    }

    @Test
    void findCurrentHike_noHike_isEmpty() {
        assertTrue(hikeService.findCurrentHike(hiker).isEmpty());
    }

    @Test
    void findCurrentHike_activeHike_returnsIt() {
        Hike hike = createFutureHike();

        assertEquals(hike.getId(), hikeService.findCurrentHike(hiker).orElseThrow().getId());
    }

    @Test
    void getHikeOfHiker_otherChat_throws() {
        Hike hike = createFutureHike();

        assertThrows(BusinessException.class, () -> hikeService.getHikeOfHiker(hike.getId(), 9999L));
        assertEquals(hike.getId(), hikeService.getHikeOfHiker(hike.getId(), 1000L).getId());
    }
}
