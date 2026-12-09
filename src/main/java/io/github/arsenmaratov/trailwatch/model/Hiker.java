package io.github.arsenmaratov.trailwatch.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "hikers")
public class Hiker extends User {
    protected Hiker() {
    }
    public Hiker(String name, long telegramChatId){
        super(name, telegramChatId);
    }
}
