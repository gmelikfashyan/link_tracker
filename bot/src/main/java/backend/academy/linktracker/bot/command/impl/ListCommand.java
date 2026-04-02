package backend.academy.linktracker.bot.command.impl;

import backend.academy.linktracker.bot.DTO.LinkResponse;
import backend.academy.linktracker.bot.DTO.ListLinksResponse;
import backend.academy.linktracker.bot.clients.ScrapperClient;
import backend.academy.linktracker.bot.command.CommandHandler;
import backend.academy.linktracker.bot.command.annotation.Command;
import backend.academy.linktracker.bot.command.exception.ScrapperApiException;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
@Command(name = "list", description = "Список отслеживаемых ссылок")
public class ListCommand implements CommandHandler {
    private final ScrapperClient scrapperClient;
    private final TelegramBotUtils telegramBotUtils;

    private static final String EMPTY_LINK_LIST_MESSAGE = "Пока что у Вас нет отслеживаемых ссылок";

    @Override
    public void execute(Update update) {
        String message;
        try {
            String text = update.message().text();
            List<String> tags = text.contains(" ")
                ? Arrays.stream(text.substring(text.indexOf(" ") + 1).split(","))
                .map(String::trim)
                .toList()
                : List.of();
            ListLinksResponse response = scrapperClient.getAllLinks(update.message().chat().id(), tags);

            if (response.size() > 0 ) {
                message = response.toString();
            }
            else {
                message = EMPTY_LINK_LIST_MESSAGE;
            }
            telegramBotUtils.sendMessage(update, message);
        } catch (ScrapperApiException ex) {
            telegramBotUtils.sendMessage(update, ex.getApiErrorResponse().description());
        }

    }
}
