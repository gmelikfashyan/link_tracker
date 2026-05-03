package backend.academy.linktracker.bot.telegram;

import static net.logstash.logback.argument.StructuredArguments.kv;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.stereotype.Component;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@RequiredArgsConstructor
@Component
public class TelegramBotUtils {
    private final TelegramBot bot;
    private static final String UNKNOWN_COMMAND_RESPONSE =
            "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд";

    public void sendMessage(Update update, String message) {
        bot.execute(new SendMessage((long) update.message().chat().id(), message));
    }

    public void sendMessage(long chatId, String message) {
        log.info("sendMessage", kv("chatId", chatId), kv("message", message));
        bot.execute(new SendMessage(chatId, message));
    }

    public void responseToUnknownCommand(Update update) {
        sendMessage(update, UNKNOWN_COMMAND_RESPONSE);
    }
}
