package io.github.arsenmaratov.trailwatch.bot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class TelegramSender {
    private TelegramClient telegramClient;

    public TelegramSender(@Value("${telegram.bot.token}") String token){
        this.telegramClient= new OkHttpTelegramClient(token);
    }

    public void send(SendMessage sendMessage) {
        try{
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
