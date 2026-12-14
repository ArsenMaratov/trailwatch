package io.github.arsenmaratov.trailwatch.bot;

import java.time.Instant;

// A hike while the hiker is still answering the questions. Only in memory:
// it becomes a real Hike (saved in the database) when the hiker taps "Yes, start".
public class HikeDraft {
    private final Instant createdAt = Instant.now();
    private String route;
    private Instant turnaroundTime;
    private Instant returnTime;
    private Instant deadline;

    public Instant getCreatedAt() { return createdAt; }
    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }
    public Instant getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(Instant turnaroundTime) { this.turnaroundTime = turnaroundTime; }
    public Instant getReturnTime() { return returnTime; }
    public void setReturnTime(Instant returnTime) { this.returnTime = returnTime; }
    public Instant getDeadline() { return deadline; }
    public void setDeadline(Instant deadline) { this.deadline = deadline; }
}
