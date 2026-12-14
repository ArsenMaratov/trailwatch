package io.github.arsenmaratov.trailwatch.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.exceptions.TelegramApiRequestException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

// The only class that talks to the Telegram API.
// It never throws: a failed call is logged, and send() reports it with false.
@Component
public class TelegramSender {
    private static final Logger log = LoggerFactory.getLogger(TelegramSender.class);

    private final TelegramClient telegramClient;

    public TelegramSender(@Value("${telegram.bot.token}") String token){
        this.telegramClient = new OkHttpTelegramClient(token);
    }

    // true if Telegram accepted the message. Alerts (Day 4) will use this to try the next contact.
    public boolean send(SendMessage sendMessage) {
        try{
            telegramClient.execute(sendMessage);
            return true;
        } catch (TelegramApiException e) {
            logFailure("send to chat " + sendMessage.getChatId(), e);
            return false;
        }
    }

    public void edit(EditMessageText editMessageText){
        try{
            telegramClient.execute(editMessageText);
        }
        catch (TelegramApiException e) {
            logFailure("edit in chat " + editMessageText.getChatId(), e);
        }
    }

    // Every button tap must be answered, or Telegram shows a spinner on the button.
    // text = null: no popup; otherwise a short popup at the top of the chat.
    public void answerCallback(String callbackQueryId, String text){
        try{
            telegramClient.execute(AnswerCallbackQuery.builder()
                    .callbackQueryId(callbackQueryId)
                    .text(text)
                    .build());
        }
        catch (TelegramApiException e) {
            logFailure("answer a button tap", e);
        }
    }

    // The command list Telegram shows when the user types "/"
    public void setCommands(){
        try{
            telegramClient.execute(SetMyCommands.builder()
                    .commands(List.of(
                            new BotCommand("start", "Open your menu"),
                            new BotCommand("help", "How TrailWatch works")))
                    .build());
        }
        catch (TelegramApiException e) {
            logFailure("set the command list", e);
        }
    }

    // 403 = the user blocked the bot or deleted the chat. That is normal, so only a warning.
    // Anything else is unexpected and logged with the full stack trace.
    private void logFailure(String what, TelegramApiException e){
        if(e instanceof TelegramApiRequestException requestError && Integer.valueOf(403).equals(requestError.getErrorCode())){
            log.warn("Could not {}: the user blocked the bot", what);
        }
        else {
            log.error("Could not {}", what, e);
        }
    }
}
