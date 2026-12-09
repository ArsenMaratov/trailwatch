package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.repository.HikerRepository;
import org.springframework.stereotype.Service;


@Service
public class HikerService {
    private final HikerRepository hikerRepository;
    public HikerService(HikerRepository hikerRepository){
        this.hikerRepository = hikerRepository;
    }
    public Hiker createHiker(String name, long telegramChatId){
        Hiker hiker = new Hiker(name, telegramChatId);
        return hikerRepository.save(hiker);
    }

    public Hiker getHiker(long id){
        return hikerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("hiker with id " + id + " does not exist"));
    }

}
