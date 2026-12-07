package io.github.arsenmaratov.trailwatch.model;

public class Contact extends User{
    private final Hiker hiker;
    public Contact(Hiker hiker, long id, String name, long telegramChatId){
        super(id,name,telegramChatId);
        this.hiker=hiker;
    }

    public Hiker getHiker(){
        return this.hiker;
    }
}
