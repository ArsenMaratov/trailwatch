package io.github.arsenmaratov.trailwatch.model;

import java.time.Instant;

public class Hike {
    public enum Status {
        ACTIVE, CANCELLED, SAFE, OVERDUE, RESCUE_IN_PROGRESS
    }
    private final long id;
    private final Hiker hiker;
    private final Instant startTime;
    private Instant returnTime;
    private final Instant turnaroundTime;
    private Instant deadline;
    private Status status;
    private final String route;

    public Hike(long id, Hiker hiker, String route, Instant startTime,
                Instant turnaroundTime, Instant returnTime, Instant deadline) {
        if(!deadline.isAfter(returnTime)){
            throw new IllegalArgumentException("Return time cant be after the deadline");
        }
        if(turnaroundTime.isAfter(returnTime)){
            throw new IllegalArgumentException("Turnaround time cant be after the return time");
        }
        this.id = id;
        this.hiker = hiker;
        this.route = route;
        this.startTime = startTime;
        this.turnaroundTime = turnaroundTime;
        this.returnTime = returnTime;
        this.deadline = deadline;
        this.status = Status.ACTIVE;   // not a parameter: every hike starts active
    }

    public long getId() {
        return id;
    }

    public Hiker getHiker() {
        return hiker;
    }

    public String getRoute() {
        return route;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getTurnaroundTime() {
        return turnaroundTime;
    }

    public Instant getReturnTime() {
        return returnTime;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public Status getStatus() {
        return status;
    }
    private void requireStatus(Status expected){
        if(this.getStatus()!=expected){
            throw new IllegalStateException("Expected state:" +expected+" but was: " +this.getStatus());
        }
    }
    private void requireStatusIn(Status... allowed) {
        for (Status s : allowed) {
            if (this.status == s) {
                return;
            }
        }
        throw new IllegalStateException("Cannot do this from status: " + this.status);
    }
    public boolean isOverdue(Instant now){
        return this.getStatus()==Status.ACTIVE&&now.isAfter(this.deadline);
    }
    public void markOverdue(){
        requireStatus(Status.ACTIVE);
        this.status=Status.OVERDUE;
    }
    public void cancel(){
        requireStatus(Status.ACTIVE);
        this.status=Status.CANCELLED;
    }
    public void startRescue(){
        requireStatus(Status.OVERDUE);
        this.status=Status.RESCUE_IN_PROGRESS;
    }
    public void markSafe() {
        requireStatusIn(Status.ACTIVE, Status.OVERDUE, Status.RESCUE_IN_PROGRESS);
        this.status = Status.SAFE;
    }
    public void extend(Instant newReturnTime, Instant newDeadline) {
        requireStatus(Status.ACTIVE);
        if (!newReturnTime.isAfter(this.returnTime)) {
            throw new IllegalArgumentException("New return time must be after the current return time");
        }
        if (!newDeadline.isAfter(newReturnTime)) {
            throw new IllegalArgumentException("Deadline must be after the new return time");
        }
        this.returnTime = newReturnTime;
        this.deadline = newDeadline;
    }
}

