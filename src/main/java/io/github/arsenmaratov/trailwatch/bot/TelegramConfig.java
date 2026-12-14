package io.github.arsenmaratov.trailwatch.bot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Configuration
@ConditionalOnProperty(name = "telegram.bot.enabled", havingValue = "true", matchIfMissing = true)
public class TelegramConfig {
    @Value("${telegram.bot.token}")
    private String token;
    @Bean
    public TelegramBotsLongPollingApplication telegramApp(TrailWatchBot bot, TelegramSender sender) throws TelegramApiException{
            TelegramBotsLongPollingApplication botsApplication = new TelegramBotsLongPollingApplication();
            botsApplication.registerBot(token,bot);
            sender.setCommands();
            return botsApplication;
    }

}
