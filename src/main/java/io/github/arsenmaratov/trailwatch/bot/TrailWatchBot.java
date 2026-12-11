package io.github.arsenmaratov.trailwatch.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class TrailWatchBot implements LongPollingSingleThreadUpdateConsumer {
    private TelegramSender telegramSender;
    public TrailWatchBot(TelegramSender telegramSender){
        this.telegramSender=telegramSender;
    }
    @Override
    public void consume(Update update) {
        if(update.hasMessage()&&update.getMessage().hasText()){
            System.out.println(update.getMessage().getFrom().getUserName()+" printed- "+update.getMessage().getText());
            SendMessage sendMessage = new SendMessage(String.valueOf(update.getMessage().getChatId()),update.getMessage().getText());
                telegramSender.send(sendMessage);
        }
    }
}
