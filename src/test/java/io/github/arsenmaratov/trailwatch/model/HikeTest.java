package io.github.arsenmaratov.trailwatch.model;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HikeTest {

    // fixed times, so every run is the same: start 00:00, turnaround 04:00, return 08:00, deadline 10:00 (UTC)
    private static final Instant START = Instant.parse("2026-12-06T00:00:00Z");
    private static final Instant TURNAROUND = START.plus(Duration.ofHours(4));
    private static final Instant RETURN = START.plus(Duration.ofHours(8));
    private static final Instant DEADLINE = START.plus(Duration.ofHours(10));

    private Hiker hiker;
    private Hike hike;

    @BeforeEach
    void setUp() {
        hiker = new Hiker("Arsen", 1000L);
        hike = new Hike(hiker, "Uchitel peak", START, TURNAROUND, RETURN, DEADLINE);
    }

    // ---------- route ----------

    @Test
    void constructor_blankRoute_throws() {
        assertThrows(BusinessException.class,
                () -> new Hike(hiker, "  ", START, TURNAROUND, RETURN, DEADLINE));
    }

    @Test
    void constructor_routeLongerThan100_throws() {
        assertThrows(BusinessException.class,
                () -> new Hike(hiker, "a".repeat(101), START, TURNAROUND, RETURN, DEADLINE));
    }

    // ---------- constructor ----------

    @Test
    void constructor_validTimes_startsActive() {
        assertEquals(Hike.Status.ACTIVE, hike.getStatus());
    }

    @Test
    void constructor_deadlineBeforeReturn_throws() {
        Instant badDeadline = RETURN.minus(Duration.ofHours(1));

        assertThrows(BusinessException.class,
                () -> new Hike(hiker, "Uchitel peak", START, TURNAROUND, RETURN, badDeadline));
    }

    @Test
    void constructor_deadlineEqualToReturn_throws() {
        assertThrows(BusinessException.class,
                () -> new Hike(hiker, "Uchitel peak", START, TURNAROUND, RETURN, RETURN));
    }

    @Test
    void constructor_turnaroundAfterReturn_throws() {
        Instant badTurnaround = RETURN.plus(Duration.ofHours(1));

        assertThrows(BusinessException.class,
                () -> new Hike(hiker, "Uchitel peak", START, badTurnaround, RETURN, DEADLINE));
    }

    @Test
    void constructor_turnaroundEqualToReturn_throws() {
        assertThrows(BusinessException.class,
                () -> new Hike(hiker, "Uchitel peak", START, RETURN, RETURN, DEADLINE));
    }

    @Test
    void constructor_startNotBeforeTurnaround_throws() {
        assertThrows(BusinessException.class,
                () -> new Hike(hiker, "Uchitel peak", TURNAROUND, TURNAROUND, RETURN, DEADLINE));
    }

    // ---------- isOverdue ----------

    @Test
    void isOverdue_activeBeforeDeadline_false() {
        assertFalse(hike.isOverdue(DEADLINE.minusSeconds(1)));
    }

    @Test
    void isOverdue_activeAfterDeadline_true() {
        assertTrue(hike.isOverdue(DEADLINE.plusSeconds(1)));
    }

    @Test
    void isOverdue_activeExactlyAtDeadline_false() {
        assertFalse(hike.isOverdue(DEADLINE));
    }

    @Test
    void isOverdue_safeAfterDeadline_false() {
        hike.markSafe();

        assertFalse(hike.isOverdue(DEADLINE.plus(Duration.ofHours(1))));
    }

    // ---------- markOverdue ----------

    @Test
    void markOverdue_fromActive_setsOverdue() {
        hike.markOverdue();

        assertEquals(Hike.Status.OVERDUE, hike.getStatus());
    }

    @Test
    void markOverdue_fromSafe_throws() {
        hike.markSafe();

        assertThrows(BusinessException.class, () -> hike.markOverdue());
        assertEquals(Hike.Status.SAFE, hike.getStatus());
    }

    // ---------- cancel ----------

    @Test
    void cancel_fromActive_setsCancelled() {
        hike.cancel();

        assertEquals(Hike.Status.CANCELLED, hike.getStatus());
    }

    @Test
    void cancel_fromOverdue_throws() {
        hike.markOverdue();

        assertThrows(BusinessException.class, () -> hike.cancel());
        assertEquals(Hike.Status.OVERDUE, hike.getStatus());
    }

    // ---------- startRescue ----------

    @Test
    void startRescue_fromOverdue_setsRescueInProgress() {
        hike.markOverdue();

        hike.startRescue();

        assertEquals(Hike.Status.RESCUE_IN_PROGRESS, hike.getStatus());
    }

    @Test
    void startRescue_fromActive_throws() {
        assertThrows(BusinessException.class, () -> hike.startRescue());
        assertEquals(Hike.Status.ACTIVE, hike.getStatus());
    }

    // ---------- markSafe ----------

    @Test
    void markSafe_fromActive_setsSafe() {
        hike.markSafe();

        assertEquals(Hike.Status.SAFE, hike.getStatus());
    }

    @Test
    void markSafe_fromRescueInProgress_setsSafe() {
        hike.markOverdue();
        hike.startRescue();

        hike.markSafe();

        assertEquals(Hike.Status.SAFE, hike.getStatus());
    }

    @Test
    void markSafe_fromSafe_throws() {
        hike.markSafe();

        assertThrows(BusinessException.class, () -> hike.markSafe());
    }

    @Test
    void markSafe_fromCancelled_throws() {
        hike.cancel();

        assertThrows(BusinessException.class, () -> hike.markSafe());
        assertEquals(Hike.Status.CANCELLED, hike.getStatus());
    }

    // ---------- extend ----------

    @Test
    void extend_validTimes_updatesReturnAndDeadline() {
        Instant newReturn = RETURN.plus(Duration.ofHours(2));
        Instant newDeadline = DEADLINE.plus(Duration.ofHours(2));

        hike.extend(newReturn, newDeadline);

        assertEquals(newReturn, hike.getReturnTime());
        assertEquals(newDeadline, hike.getDeadline());
    }

    @Test
    void extend_newReturnBeforeCurrentReturn_throws() {
        Instant earlierReturn = RETURN.minus(Duration.ofHours(1));

        assertThrows(BusinessException.class, () -> hike.extend(earlierReturn, DEADLINE));
        assertEquals(RETURN, hike.getReturnTime());   // nothing changed
    }

    @Test
    void extend_newReturnEqualToCurrentReturn_throws() {
        assertThrows(BusinessException.class, () -> hike.extend(RETURN, DEADLINE));
    }

    @Test
    void extend_deadlineBeforeNewReturn_throws() {
        Instant newReturn = RETURN.plus(Duration.ofHours(2));
        Instant badDeadline = RETURN.plus(Duration.ofHours(1));

        assertThrows(BusinessException.class, () -> hike.extend(newReturn, badDeadline));
    }

    @Test
    void extend_deadlineEqualToNewReturn_throws() {
        Instant newReturn = RETURN.plus(Duration.ofHours(2));

        assertThrows(BusinessException.class, () -> hike.extend(newReturn, newReturn));
    }

    @Test
    void extend_fromCancelled_throws() {
        hike.cancel();
        Instant newReturn = RETURN.plus(Duration.ofHours(2));
        Instant newDeadline = DEADLINE.plus(Duration.ofHours(2));

        assertThrows(BusinessException.class, () -> hike.extend(newReturn, newDeadline));
    }
}
