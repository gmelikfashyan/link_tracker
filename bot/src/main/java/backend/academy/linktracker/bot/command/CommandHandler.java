package backend.academy.linktracker.bot.command;

import com.pengrad.telegrambot.model.Update;

public interface CommandHandler {
    void execute(Update update);
}
