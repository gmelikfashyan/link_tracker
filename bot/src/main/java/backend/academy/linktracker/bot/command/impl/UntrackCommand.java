package backend.academy.linktracker.bot.command.impl;

import backend.academy.linktracker.bot.DTO.LinkResponse;
import backend.academy.linktracker.bot.DTO.RemoveLinkRequest;
import backend.academy.linktracker.bot.clients.ScrapperClient;
import backend.academy.linktracker.bot.command.CommandHandler;
import backend.academy.linktracker.bot.command.annotation.Command;
import backend.academy.linktracker.bot.command.exception.ScrapperApiException;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@Command(name = "untrack", description = "Перестать отслеживать ссылку")
public class UntrackCommand implements CommandHandler {
    private final ScrapperClient scrapperClient;
    private final TelegramBotUtils telegramBotUtils;
    private static final String LINK_HAS_BEEN_REMOVED = "Ссылка %s больше не отслеживается";

    @Override
    public void execute(Update update) {
        String text = update.message().text();
        if (isValid(text)) {
            String url = text.split(" ")[1];
            RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest(url);
            try {
                LinkResponse response =
                        scrapperClient.removeLink(update.message().chat().id(), removeLinkRequest);
                telegramBotUtils.sendMessage(update, LINK_HAS_BEEN_REMOVED.formatted(response.url()));
            } catch (ScrapperApiException ex) {
                telegramBotUtils.sendMessage(update, ex.getApiErrorResponse().description());
            }
        }
    }

    private boolean isValid(String text) {
        return text.split(" ").length == 2;
    }
}
