package backend.academy.linktracker.bot.command.impl;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.bot.clients.ScrapperClient;
import backend.academy.linktracker.bot.command.CommandHandler;
import backend.academy.linktracker.bot.command.annotation.Command;
import backend.academy.linktracker.bot.command.exception.ScrapperApiException;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.stereotype.Component;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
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
        } catch (ScrapperApiException ex) {
            log.error(
                    "Chat is Already registered",
                    kv("chat_id", update.message().chat()),
                    kv("description", ex.getApiErrorResponse().description()));
        }
    }
}
