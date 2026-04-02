package backend.academy.linktracker.bot.command.impl;

import backend.academy.linktracker.bot.clients.ScrapperClient;
import backend.academy.linktracker.bot.command.CommandHandler;
import backend.academy.linktracker.bot.command.annotation.Command;
import backend.academy.linktracker.bot.command.exception.ScrapperApiException;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@RequiredArgsConstructor
@Component
@Command(name = "start", description = "Начало работы")
public class StartCommand implements CommandHandler {
    public static final String START_COMMAND_MESSAGE =
            "Добро пожаловать, %s! Используйте /help или меню, чтобы посмотреть доступные команды.";
    private final TelegramBotUtils telegramBotUtils;
    private final ScrapperClient scrapperClient;

    @Override
    public void execute(Update update) {
        Message message = update.message();
        String userFirstName = message.from().firstName();
        String messageToUser = START_COMMAND_MESSAGE.formatted(userFirstName);
        telegramBotUtils.sendMessage(update, messageToUser);
        try {
            scrapperClient.registerChat(update.message().chat().id());
        } catch (ScrapperApiException _) {

        }
    }
}
