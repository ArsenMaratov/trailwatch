package io.github.arsenmaratov.trailwatch.bot;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Remembers, per chat, which question the bot is waiting to have answered.
// Each update reaches the bot alone, so this is how the bot connects
// "please send the hiker's id" with the "42" that arrives in a later update.
// Kept in memory: after a restart it is empty and the user just taps the button again.
@Component
public class PendingStore {
    // ConcurrentHashMap: safe if two threads ever read and write at the same time
    private final Map<Long, PendingAction> pending = new ConcurrentHashMap<>();
    // the name a user is confirming (Telegram first name or a typed one), kept until registration ends
    private final Map<Long, String> names = new ConcurrentHashMap<>();

    // the bot asked a question and now waits for the answer from this chat
    public void put(long chatId, PendingAction action) {
        pending.put(chatId, action);
    }

    // what this chat owes the bot, or null if nothing
    public PendingAction get(long chatId) {
        return pending.get(chatId);
    }

    // the answer arrived (or the user started over), stop waiting
    public void remove(long chatId) {
        pending.remove(chatId);
        names.remove(chatId);
    }

    public void putName(long chatId, String name) {
        names.put(chatId, name);
    }

    // the remembered name, or null if nothing (for example after an app restart)
    public String getName(long chatId) {
        return names.get(chatId);
    }
}
