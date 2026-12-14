package io.github.arsenmaratov.trailwatch.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
// The database also refuses the same person twice for one hiker (backup for the check in ContactService)
@Table(name = "contacts",
        uniqueConstraints = @UniqueConstraint(columnNames = {"hiker_id", "telegram_chat_id"}))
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
