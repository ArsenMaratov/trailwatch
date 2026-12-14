package io.github.arsenmaratov.trailwatch.bot;

// What the bot is waiting for from a chat, after it asked a question.
// Add new values here when the bot asks new questions.
public enum PendingAction {
    WAITING_HIKER_INVITE_CODE, WAITING_HIKER_NAME, WAITING_CONTACT_NAME,
    // the hike questions, in this order
    WAITING_HIKE_ROUTE, WAITING_HIKE_TURNAROUND, WAITING_HIKE_RETURN, WAITING_HIKE_DEADLINE, WAITING_HIKE_CONFIRM;

    public boolean isHikeStep() {
        return this == WAITING_HIKE_ROUTE || this == WAITING_HIKE_TURNAROUND || this == WAITING_HIKE_RETURN
                || this == WAITING_HIKE_DEADLINE || this == WAITING_HIKE_CONFIRM;
    }
}
