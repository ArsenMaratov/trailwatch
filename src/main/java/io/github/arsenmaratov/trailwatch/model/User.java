package io.github.arsenmaratov.trailwatch.model;

abstract public class User {
    private final long id;
    private String name;
    private final long telegramChatId;

    protected User(long id, String name, long telegramChatId){
        this.id=id;
        this.name=name;
        this.telegramChatId=telegramChatId;
    }
    public long getId(){
        return this.id;
    }
    public String getName(){
        return this.name;
    }
    public long getTelegramChatId(){
        return this.telegramChatId;
    }
}
