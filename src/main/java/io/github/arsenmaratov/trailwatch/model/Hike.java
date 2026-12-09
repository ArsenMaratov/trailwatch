package io.github.arsenmaratov.trailwatch.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name="hikes")
public class Hike {
    public enum Status {
        ACTIVE, CANCELLED, SAFE, OVERDUE, RESCUE_IN_PROGRESS
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name="hiker_id", nullable = false)
    private Hiker hiker;
    private Instant startTime;
    private Instant returnTime;
    private Instant turnaroundTime;
    private Instant deadline;
    @Enumerated(EnumType.STRING)
    private Status status;
    private String route;

    protected Hike() {
    }
    public Hike(Hiker hiker, String route, Instant startTime,
                Instant turnaroundTime, Instant returnTime, Instant deadline) {
        if(!deadline.isAfter(returnTime)){
            throw new IllegalArgumentException("Deadline must be after the return time");
        }
        if(!turnaroundTime.isBefore(returnTime)){
            throw new IllegalArgumentException("Turnaround time must be before the return time");
        }
        if(!startTime.isBefore(turnaroundTime)){
            throw new IllegalArgumentException("Start time must be before the turnaround time");
        }
        this.hiker = hiker;
        this.route = route;
        this.startTime = startTime;
        this.turnaroundTime = turnaroundTime;
        this.returnTime = returnTime;
        this.deadline = deadline;
        this.status = Status.ACTIVE;   // not a parameter: every hike starts active
    }

    public Long getId() {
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

