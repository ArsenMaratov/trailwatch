package io.github.arsenmaratov.trailwatch.model;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
abstract public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private long telegramChatId;

    protected User() {
    }

    protected User(String name, long telegramChatId){
        checkName(name);
        this.name=name;
        this.telegramChatId=telegramChatId;
    }
    // Names come from Telegram or are typed by the user. Telegram allows 64 characters, we keep 40.
    public static final int MAX_NAME_LENGTH = 40;

    // Used by the constructor, and by the bot to answer right when a name is typed
    public static void checkName(String name){
        if(name == null || name.isBlank() || name.length() > MAX_NAME_LENGTH){
            throw new BusinessException("Please send a name with 1 to " + MAX_NAME_LENGTH + " characters.");
        }
    }
    public Long getId(){
        return this.id;
    }
    public String getName(){
        return this.name;
    }
    public long getTelegramChatId(){
        return this.telegramChatId;
    }
}
