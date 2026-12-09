package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hike;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.repository.HikeRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class HikeService {
    private final ContactService contactService;
    private final HikeRepository hikeRepository;

    public HikeService(ContactService contactService, HikeRepository hikeRepository) {
        this.contactService = contactService;
        this.hikeRepository = hikeRepository;
    }

    public Hike createHike(Hiker hiker, String route, Instant turnaroundTime, Instant returnTime, Instant deadline){
        if(contactService.getContactsForHiker(hiker).isEmpty()){
            throw new IllegalStateException("Add at least one contact first");
        }
        Instant now = Instant.now();
        if(!turnaroundTime.isAfter(now)){
            // turnaround < return < deadline is checked by Hike, so this also covers return and deadline
            throw new IllegalArgumentException("Turnaround time must be in the future");
        }
        Hike hike = new Hike(hiker, route, now, turnaroundTime, returnTime, deadline);
        return hikeRepository.save(hike);
    }
    public Hike getHike(long id){
        return hikeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("hike with id " + id + " does not exist"));
    }
    @Transactional
    public void markHikeSafe(long id){
        getHike(id).markSafe();
    }

    @Transactional
    public void cancelHike(long id){
        getHike(id).cancel();
    }

    @Transactional
    public void extendHike(long id, Instant newReturnTime, Instant newDeadline){
        getHike(id).extend(newReturnTime,newDeadline);
    }

    @Transactional
    public void markHikeOverdue(long id){
        getHike(id).markOverdue();
    }
    public boolean isHikeOverdue(long id){
        return getHike(id).isOverdue(Instant.now());
    }
    public List<Hike> getAllOverdue(){
        return hikeRepository.findByStatusAndDeadlineBefore(Hike.Status.ACTIVE, Instant.now());
    }
}
