package io.github.arsenmaratov.trailwatch.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "contacts")
public class Contact extends User {
    @ManyToOne
    @JoinColumn(name = "hiker_id", nullable = false)
    private Hiker hiker;
    protected Contact() {
    }
    public Contact(Hiker hiker, String name, long telegramChatId){
        super(name, telegramChatId);
        this.hiker = hiker;
    }

    public Hiker getHiker(){
        return this.hiker;
    }
}
