package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import io.github.arsenmaratov.trailwatch.model.Hike;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.repository.HikeRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class HikeService {
    private final ContactService contactService;
    private final HikeRepository hikeRepository;

    public HikeService(ContactService contactService, HikeRepository hikeRepository) {
        this.contactService = contactService;
        this.hikeRepository = hikeRepository;
    }

    // Rules for starting a hike. The bot calls this before asking the hike questions,
    // createHike calls it again before saving.
    public void checkCanStartHike(Hiker hiker){
        if(contactService.getContactsForHiker(hiker).isEmpty()){
            throw new BusinessException("Add at least one contact first.");
        }
        if(hikeRepository.existsByHikerIdAndStatusIn(hiker.getId(), Hike.UNFINISHED)){
            throw new BusinessException("You already have a hike in progress. Finish or cancel it first.");
        }
    }

    public Hike createHike(Hiker hiker, String route, Instant turnaroundTime, Instant returnTime, Instant deadline){
        checkCanStartHike(hiker);
        Instant now = Instant.now();
        if(!turnaroundTime.isAfter(now)){
            // turnaround < return < deadline is checked by Hike, so this also covers return and deadline
            throw new BusinessException("Turnaround time must be in the future.");
        }
        Hike hike = new Hike(hiker, route, now, turnaroundTime, returnTime, deadline);
        return hikeRepository.save(hike);
    }
    public Hike getHike(long id){
        return hikeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("This hike no longer exists."));
    }
    // the hike the hiker is on right now (active, overdue or rescue), if any
    public Optional<Hike> findCurrentHike(Hiker hiker){
        return hikeRepository.findFirstByHikerIdAndStatusInOrderByIdDesc(hiker.getId(), Hike.UNFINISHED);
    }

    // Loads a hike only for its own hiker: button data carries the hike id, so check who is asking
    public Hike getHikeOfHiker(long hikeId, long hikerChatId){
        Hike hike = getHike(hikeId);
        if(hike.getHiker().getTelegramChatId() != hikerChatId){
            throw new BusinessException("This is not your hike.");
        }
        return hike;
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
