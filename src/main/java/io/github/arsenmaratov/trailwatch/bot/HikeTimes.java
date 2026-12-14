package io.github.arsenmaratov.trailwatch.bot;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Turns typed times like "5:30" into exact moments, and moments back into text.
// The hiker only types a clock time. The date is worked out: it is the next time
// the clock shows that time after the previous step (so a night start works across midnight).
public final class HikeTimes {
    private static final Pattern TIME = Pattern.compile("(\\d{1,2})[:.](\\d{2})");
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm, EEE d MMM", Locale.ENGLISH);

    private HikeTimes() {
    }

    // "5:30", "05:30" or "05.30" -> 05:30. Anything else -> BusinessException
    public static LocalTime parse(String text){
        Matcher matcher = TIME.matcher(text.trim());
        if(matcher.matches()){
            int hour = Integer.parseInt(matcher.group(1));
            int minute = Integer.parseInt(matcher.group(2));
            if(hour <= 23 && minute <= 59){
                return LocalTime.of(hour, minute);
            }
        }
        throw new BusinessException("Please send a time like 05:30.");
    }

    // The first moment after `after` when the clock in `zone` shows `time`: later today, or tomorrow
    public static Instant nextAfter(LocalTime time, Instant after, ZoneId zone){
        ZonedDateTime candidate = after.atZone(zone).with(time);
        if(!candidate.toInstant().isAfter(after)){
            candidate = candidate.plusDays(1);
        }
        return candidate.toInstant();
    }

    // "05:30, Tue 15 Dec"
    public static String format(Instant instant, ZoneId zone){
        return FORMAT.format(instant.atZone(zone));
    }
}
