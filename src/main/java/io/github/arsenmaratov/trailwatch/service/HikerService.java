package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class HikerService {
    private final Map<Long,Hiker> hikers = new HashMap<>(); 

    public Hiker createHiker(String name, long telegramChatid){
        long id = hikers.size()+1;
        Hiker hiker = new Hiker(id,name, telegramChatid);
        hikers.put(id,hiker);
        return hiker;
    }

    public Hiker getHiker(long id){
        Hiker hiker = hikers.get(id);
        if(hiker==null){
            throw new IllegalArgumentException("hiker with id " + id + " does not exist");
        }
        return hiker;
    }

}
