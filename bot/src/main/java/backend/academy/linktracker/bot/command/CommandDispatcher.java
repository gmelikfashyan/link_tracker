package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class CommandDispatcher {
    private final CommandRepository commandRepository;
    private final TelegramBotUtils telegramBotUtils;

    public void dispatch(Update update) {
        String text = update.message().text();
        String commandName = text.contains(" ") ? text.substring(1, text.indexOf(" ")) : text.substring(1);

        Optional<CommandHandler> optionalHandler = commandRepository.getHandlerByCommandName(commandName);
        optionalHandler.ifPresentOrElse(
                commandHandler -> {
                    commandHandler.execute(update);
                },
                () -> {
                    telegramBotUtils.responseToUnknownCommand(update);
                });
    }
}
