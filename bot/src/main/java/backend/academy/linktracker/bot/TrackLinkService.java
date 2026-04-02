package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.DTO.AddLinkRequest;
import backend.academy.linktracker.bot.DTO.LinkResponse;
import backend.academy.linktracker.bot.clients.ScrapperClient;
import backend.academy.linktracker.bot.command.exception.ScrapperApiException;
import backend.academy.linktracker.bot.telegram.BotState;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrackLinkService {
    private final UserContextRepository userContextRepository;
    private final TelegramBotUtils telegramBotUtils;
    private final ScrapperClient scrapperClient;

    private static final String LINK_IS_ADDED = "Вы можете указать теги для этой ссылки через запятую.";
    private static final String LINK_IS_TRACKED = "Ссылка, %s добавлена в отслеживаемое!";

    private boolean isCancelCommand(String text) {
        return text.equalsIgnoreCase("/cancel") || text.startsWith("/");
    }

    public void save(UserContext context) {
        userContextRepository.save(context);
    }

    public UserContext getOrCreateUserContext(Long chatId) {
        return userContextRepository.getOrCreate(chatId);
    }

    public void addLinkUrl(UserContext context, Update update) {
        String text = update.message().text();
        if (isCancelCommand(text)) {
            cancel(context);
        }
        else {
            context.setUlr(text);
            context.setState(BotState.WAITING_FOR_TAGS);
            userContextRepository.save(context);
            telegramBotUtils.sendMessage(update, LINK_IS_ADDED);
        }
    }

    private List<String> getTagsFromMessageText(String text) {
        return Arrays.stream(text.split(","))
            .map(String::trim)
            .toList();
    }

    public void addTagsAndFinish(UserContext context, Update update) {
        String text = update.message().text();
        if (isCancelCommand(text)) {
            cancel(context);
        }
        else {
            List<String> tags = getTagsFromMessageText(text);
            context.setTags(tags);
            userContextRepository.save(context);
            try {
                LinkResponse response = sendAddLinkRequest(context, update);
                telegramBotUtils.sendMessage(update, LINK_IS_TRACKED.formatted(response.url()));
            }
            catch (ScrapperApiException ex) {
                telegramBotUtils.sendMessage(update, ex.getApiErrorResponse().description());
            }
            finally {
                cleanUpContext(context);
            }
        }
    }

    private void cleanUpContext(UserContext context) {
        context.setState(BotState.IDLE);
        context.setUlr(null);
        context.setTags(null);
        userContextRepository.save(context);
    }

    private void cancel(UserContext context) {
        cleanUpContext(context);
    }

    private LinkResponse sendAddLinkRequest(UserContext context, Update update) {
        AddLinkRequest addLinkRequest = new AddLinkRequest(context.getUlr(), context.getTags());
        return scrapperClient.addLink(update.message().chat().id(),addLinkRequest);
    }
}
