package backend.academy.linktracker.bot.command.impl;

import backend.academy.linktracker.bot.command.CommandHandler;
import backend.academy.linktracker.bot.command.CommandRepository;
import backend.academy.linktracker.bot.command.annotation.Command;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
@Command(name = "help", description = "Список доступных команд")
public class HelpCommand implements CommandHandler {
    private final TelegramBotUtils telegramBotUtils;
    private final CommandRepository commandRepository;

    @Override
    public void execute(Update update) {
        List<Command> commands = commandRepository.getCommandsMeta();
        StringBuilder response = new StringBuilder();
        for (Command command : commands) {
            response.append("/")
                    .append(command.name())
                    .append(" - ")
                    .append(command.description())
                    .append("\n");
        }
        telegramBotUtils.sendMessage(update, response.toString());
    }
}
