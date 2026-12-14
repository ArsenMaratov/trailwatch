package io.github.arsenmaratov.trailwatch.model;

import java.security.SecureRandom;

public class InviteCodes {
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom secureRandom = new SecureRandom();

    public static String generateInviteCode(int length){
        StringBuilder sb = new StringBuilder();
        for(int i=0;i<length;i++){
            int randomIndex =secureRandom.nextInt(ALPHABET.length());
            sb.append(ALPHABET.charAt(randomIndex));
        }
        return sb.toString();
    }
}
