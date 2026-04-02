package backend.academy.linktracker.bot.telegram;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.bot.UpdateService;
import backend.academy.linktracker.bot.command.CommandDispatcher;
import backend.academy.linktracker.bot.command.CommandRepository;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.stereotype.Component;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@RequiredArgsConstructor
@Component
public class TelegramBotService {
    private final TelegramBot bot;
    private final CommandRepository commandRepository;
    private final UpdateService updateService;

    @PostConstruct
    public void init() {
        startListening();
        refreshBotCommands();
    }

    private void startListening() {
        bot.setUpdatesListener(
                updates -> {
                    updates.stream().forEach(this::handleUpdate);
                    return UpdatesListener.CONFIRMED_UPDATES_ALL;
                },
                exception -> {
                    log.error(
                            "Telegram API error",
                            kv("error_code", exception.response().errorCode()),
                            kv("description", exception.response().description()));
                });
        log.info("Start Telegram API listening");
    }

    public void refreshBotCommands() {
        bot.execute(new SetMyCommands(getBotCommands()));
        log.info("Refresh Telegram API commands");
    }

    private void handleUpdate(Update update) {
        if (update.message() != null && update.message().text() != null) {
            updateService.processUpdate(update);
        }
    }

    private BotCommand[] getBotCommands() {
        return commandRepository.getCommandsMeta().stream()
                .map(command -> new BotCommand(command.name(), command.description()))
                .toArray(BotCommand[]::new);
    }

    @PreDestroy
    public void destroy() {
        bot.removeGetUpdatesListener();
    }
}
