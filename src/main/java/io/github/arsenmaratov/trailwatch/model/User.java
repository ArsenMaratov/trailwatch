package io.github.arsenmaratov.trailwatch.model;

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
        this.name=name;
        this.telegramChatId=telegramChatId;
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
