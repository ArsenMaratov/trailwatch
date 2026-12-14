package io.github.arsenmaratov.trailwatch.model;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name="hikes")
public class Hike {
    public enum Status {
        ACTIVE, CANCELLED, SAFE, OVERDUE, RESCUE_IN_PROGRESS
    }
    // the hike is still going on: the hiker is out there and the contacts are needed
    public static final List<Status> UNFINISHED = List.of(Status.ACTIVE, Status.OVERDUE, Status.RESCUE_IN_PROGRESS);
    public static final int MAX_ROUTE_LENGTH = 100;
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
        checkRoute(route);
        if(!deadline.isAfter(returnTime)){
            throw new BusinessException("Deadline must be after the return time.");
        }
        if(!turnaroundTime.isBefore(returnTime)){
            throw new BusinessException("Turnaround time must be before the return time.");
        }
        if(!startTime.isBefore(turnaroundTime)){
            throw new BusinessException("Start time must be before the turnaround time.");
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
            throw new BusinessException("This hike is " + describe(this.status) + ", so this is not possible.");
        }
    }
    private void requireStatusIn(Status... allowed) {
        for (Status s : allowed) {
            if (this.status == s) {
                return;
            }
        }
        throw new BusinessException("This hike is " + describe(this.status) + ", so this is not possible.");
    }
    // Used by the constructor, and by the bot to answer right when the route is typed
    public static void checkRoute(String route){
        if(route == null || route.isBlank() || route.length() > MAX_ROUTE_LENGTH){
            throw new BusinessException("Please send a route with 1 to " + MAX_ROUTE_LENGTH + " characters.");
        }
    }
    // "RESCUE_IN_PROGRESS" -> "rescue in progress", for messages to the user
    private static String describe(Status status){
        return status.name().toLowerCase().replace('_', ' ');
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
            throw new BusinessException("New return time must be after the current return time.");
        }
        if (!newDeadline.isAfter(newReturnTime)) {
            throw new BusinessException("Deadline must be after the new return time.");
        }
        this.returnTime = newReturnTime;
        this.deadline = newDeadline;
    }
}

