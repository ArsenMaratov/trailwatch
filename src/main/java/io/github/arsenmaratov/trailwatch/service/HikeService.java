package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hike;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HikeService {
    private final Map<Long, Hike> hikes = new HashMap<>();
    private final ContactService contactService;

    public HikeService(ContactService contactService) {
        this.contactService = contactService;
    }

    public Hike createHike(Hiker hiker, String route, Instant turnaroundTime, Instant returnTime, Instant deadline){
        if(contactService.getContactsForHiker(hiker).isEmpty()){
            throw new IllegalStateException("Add at least one contact first");
        }
        long id = hikes.size()+1;
        Hike hike = new Hike(id,hiker,route,Instant.now(), turnaroundTime, returnTime,deadline);
        hikes.put(id,hike);
        return hike;
    }
    public Hike getHike(long id){
        Hike hike = hikes.get(id);
        if(hike==null){
            throw new IllegalArgumentException("Hike with id " + id + " does not exist");
        }
        return hike;
    }

    public void markHikeSafe(long id){
        getHike(id).markSafe();
    }

    public void cancelHike(long id){
        getHike(id).cancel();
    }

    public void extendHike(long id, Instant newReturnTime, Instant newDeadline){
        getHike(id).extend(newReturnTime,newDeadline);
    }

    public void markHikeOverdue(long id){
        getHike(id).markOverdue();
    }
    public boolean isHikeOverdue(long id){
        return getHike(id).isOverdue(Instant.now());
    }
    public List<Hike> getAllOverdue(){
        List<Hike> overdue = new ArrayList<>();
        for(Hike hike: hikes.values()){
            if(hike.isOverdue(Instant.now())){
                overdue.add(hike);
            }
        }
        return overdue;
    }
}
