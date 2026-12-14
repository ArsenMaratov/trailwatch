package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import io.github.arsenmaratov.trailwatch.repository.HikerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class HikerService {
    private final HikerRepository hikerRepository;
    // see trailwatch.dev-mode in application.yaml
    private final boolean devMode;

    public HikerService(HikerRepository hikerRepository, @Value("${trailwatch.dev-mode:false}") boolean devMode){
        this.hikerRepository = hikerRepository;
        this.devMode = devMode;
    }
    public Hiker createHiker(String name, long telegramChatId){
        if(!devMode && hikerRepository.findFirstByTelegramChatIdOrderByIdDesc(telegramChatId).isPresent()){
            throw new BusinessException("You are already registered as a hiker.");
        }
        Hiker hiker = new Hiker(name, telegramChatId);
        return hikerRepository.save(hiker);
    }

    public Hiker getHiker(long id){
        return hikerRepository.findById(id)
                .orElseThrow(() -> new BusinessException("This hiker no longer exists."));
    }
    public Hiker getHikerByInviteCode(String inviteCode){
        return hikerRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new BusinessException("Invalid invitation code. Please check it and send it again."));
    }
    // empty if this chat is not a hiker
    public Optional<Hiker> findHikerByChatId(long chatId){
        return hikerRepository.findFirstByTelegramChatIdOrderByIdDesc(chatId);
    }
    public Hiker getHikerByChatId(long chatId){
        return hikerRepository.findFirstByTelegramChatIdOrderByIdDesc(chatId)
                .orElseThrow(() -> new BusinessException("You are not registered as a hiker. Send /start."));
    }

}
