package io.github.arsenmaratov.trailwatch.bot;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// plain JUnit: no Spring, no database
class HikeTimesTest {
    private static final ZoneId BISHKEK = ZoneId.of("Asia/Bishkek");   // UTC+6

    @Test
    void parse_validFormats_returnTime() {
        assertEquals(LocalTime.of(5, 30), HikeTimes.parse("5:30"));
        assertEquals(LocalTime.of(5, 30), HikeTimes.parse("05:30"));
        assertEquals(LocalTime.of(5, 30), HikeTimes.parse(" 05.30 "));
        assertEquals(LocalTime.of(23, 59), HikeTimes.parse("23:59"));
    }

    @Test
    void parse_invalidText_throws() {
        assertThrows(BusinessException.class, () -> HikeTimes.parse("abc"));
        assertThrows(BusinessException.class, () -> HikeTimes.parse("24:00"));
        assertThrows(BusinessException.class, () -> HikeTimes.parse("5:7"));
        assertThrows(BusinessException.class, () -> HikeTimes.parse("5"));
    }

    @Test
    void nextAfter_laterSameDay_staysToday() {
        Instant after = Instant.parse("2026-12-14T04:00:00Z");   // 10:00 in Bishkek
        assertEquals(Instant.parse("2026-12-14T08:00:00Z"),       // 14:00 in Bishkek, same day
                HikeTimes.nextAfter(LocalTime.of(14, 0), after, BISHKEK));
    }

    @Test
    void nextAfter_earlierTime_movesToTomorrow() {
        Instant after = Instant.parse("2026-12-14T16:00:00Z");   // 22:00 in Bishkek
        assertEquals(Instant.parse("2026-12-14T23:30:00Z"),       // 05:30 next day in Bishkek
                HikeTimes.nextAfter(LocalTime.of(5, 30), after, BISHKEK));
    }

    @Test
    void nextAfter_sameTime_movesToTomorrow() {
        Instant after = Instant.parse("2026-12-14T04:00:00Z");   // 10:00 in Bishkek
        assertEquals(Instant.parse("2026-12-15T04:00:00Z"),
                HikeTimes.nextAfter(LocalTime.of(10, 0), after, BISHKEK));
    }

    @Test
    void format_showsLocalTimeAndDate() {
        assertEquals("05:30, Tue 15 Dec", HikeTimes.format(Instant.parse("2026-12-14T23:30:00Z"), BISHKEK));
    }
}
