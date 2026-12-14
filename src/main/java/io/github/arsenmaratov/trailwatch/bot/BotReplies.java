package io.github.arsenmaratov.trailwatch.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

// Short helpers so the flows don't repeat the SendMessage / EditMessageText builders.
@Component
public class BotReplies {
    private final TelegramSender telegramSender;

    public BotReplies(TelegramSender telegramSender){
        this.telegramSender = telegramSender;
    }

    // true if Telegram accepted the message (false: e.g. the user blocked the bot)
    public boolean send(long chatId, String text){
        return telegramSender.send(SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build());
    }

    public boolean send(long chatId, String text, InlineKeyboardMarkup menu){
        return telegramSender.send(SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .replyMarkup(menu)
                .build());
    }

    // Replaces the text of a message the bot sent earlier; its buttons disappear
    public void edit(long chatId, int messageId, String text){
        telegramSender.edit(EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(text)
                .build());
    }

    // Same, but puts new buttons under the message
    public void edit(long chatId, int messageId, String text, InlineKeyboardMarkup menu){
        telegramSender.edit(EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(text)
                .replyMarkup(menu)
                .build());
    }

    // Answers a button tap. popupText = null: just stop the spinner
    public void answerTap(String callbackQueryId, String popupText){
        telegramSender.answerCallback(callbackQueryId, popupText);
    }
}
