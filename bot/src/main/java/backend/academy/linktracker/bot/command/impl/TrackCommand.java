package backend.academy.linktracker.bot.command.impl;

import backend.academy.linktracker.bot.TrackLinkService;
import backend.academy.linktracker.bot.UserContext;
import backend.academy.linktracker.bot.UserContextRepository;
import backend.academy.linktracker.bot.command.CommandHandler;
import backend.academy.linktracker.bot.command.annotation.Command;
import backend.academy.linktracker.bot.telegram.BotState;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.aspectj.bridge.ICommand;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@Command(name = "track", description = "Начать отслеживание ссылки")
public class TrackCommand implements CommandHandler {
    private final TrackLinkService trackLinkService;
    private final TelegramBotUtils telegramBotUtils;
    private static final String START_TRACK_DIALOG_MESSAGE = "Введите ссылку для отслеживания или отмените действие командой /cancel";

    @Override
    public void execute(Update update) {
        UserContext context = trackLinkService.getOrCreateUserContext(update.message().chat().id());
        context.setState(BotState.WAITING_FOR_URL);
        trackLinkService.save(context);
        telegramBotUtils.sendMessage(update, START_TRACK_DIALOG_MESSAGE);
    }
}
