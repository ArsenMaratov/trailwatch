package io.github.arsenmaratov.trailwatch.bot;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// One unfinished hike draft per chat, in memory (like PendingStore).
// A draft older than 30 minutes is thrown away, so stale answers can't start a hike.
@Component
public class HikeDraftStore {
    private static final Duration MAX_AGE = Duration.ofMinutes(30);
    private final Map<Long, HikeDraft> drafts = new ConcurrentHashMap<>();

    public void put(long chatId, HikeDraft draft) {
        drafts.put(chatId, draft);
    }

    // the draft, or null if there is none or it expired
    public HikeDraft get(long chatId) {
        HikeDraft draft = drafts.get(chatId);
        if(draft != null && draft.getCreatedAt().plus(MAX_AGE).isBefore(Instant.now())){
            drafts.remove(chatId);
            return null;
        }
        return draft;
    }

    public void remove(long chatId) {
        drafts.remove(chatId);
    }
}
