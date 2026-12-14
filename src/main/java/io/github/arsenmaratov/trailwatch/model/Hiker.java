package io.github.arsenmaratov.trailwatch.model;

import jakarta.persistence.*;

@Entity
@Table(name = "hikers")
public class Hiker extends User {
    @Column(name = "invite_code", nullable = false,unique = true,length = 8)
    private String inviteCode;
    protected Hiker() {
    }
    public Hiker(String name, long telegramChatId){
        super(name, telegramChatId);
        this.inviteCode=InviteCodes.generateInviteCode(8);
    }
    public String getInviteCode(){
        return this.inviteCode;
    }
}
