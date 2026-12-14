package io.github.arsenmaratov.trailwatch.exception;

// A rule of the app was broken by what the user did (wrong code, 4th contact, ...).
// The message is written for the user: the bot shows it as it is.
// Everything else (database down, Telegram error, a bug) is NOT a BusinessException:
// the bot logs it and shows a generic "try again later".
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
