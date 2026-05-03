package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.DTO.AddLinkRequest;
import backend.academy.linktracker.bot.DTO.ApiErrorResponse;
import backend.academy.linktracker.bot.DTO.LinkResponse;
import backend.academy.linktracker.bot.clients.ScrapperClient;
import backend.academy.linktracker.bot.command.exception.ScrapperApiException;
import backend.academy.linktracker.bot.telegram.BotState;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackLinkServiceTest {
    @Mock
    private UserContextRepository userContextRepository;

    @Mock
    private TelegramBotUtils telegramBotUtils;

    @Mock
    private ScrapperClient scrapperClient;

    @InjectMocks
    private TrackLinkService trackLinkService;

    @Test
    void addTagsAndFinish_whenUrlIsValidAndLinkNotTracks_thenSendSuccessMessageAboutTracking() {
        UserContext userContext = new UserContext(1L);
        userContext.setState(BotState.WAITING_FOR_TAGS);
        String correctUrl = "https://github.com/user/repo";
        userContext.setUlr(correctUrl);
        String messageText = "Ссылка, %s добавлена в отслеживаемое!".formatted(correctUrl);
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        Long chatId = 1L;
        String text = "tag1, tag2";
        List<String> tags = List.of("tag1", "tag2");
        LinkResponse linkResponse = new LinkResponse(null, correctUrl, tags);
        Update update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);
        Mockito.doReturn(linkResponse).when(scrapperClient).addLink(chatId, new AddLinkRequest(correctUrl, tags));

        trackLinkService.addTagsAndFinish(userContext, update);

        Mockito.verify(telegramBotUtils, Mockito.times(1)).sendMessage(update, messageText);
    }

    @Test
    void addTagsAndFinish_whenUrlIsNotValidAndLinkNotTracks_thenSendErrorMessageAboutTracking() {
        UserContext userContext = new UserContext(1L);
        userContext.setState(BotState.WAITING_FOR_TAGS);
        String unCorrectUrl = "tbank://github.com/user/repo";
        userContext.setUlr(unCorrectUrl);
        String BAD_REQUEST_DESCRIPTION = "Некорректные параметры запроса";
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        Long chatId = 1L;
        String text = "tag1, tag2";
        List<String> tags = List.of("tag1", "tag2");
        ApiErrorResponse apiErrorResponse = new ApiErrorResponse(BAD_REQUEST_DESCRIPTION, "400", "", "", List.of());
        Update update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);
        Mockito.doThrow(new ScrapperApiException(apiErrorResponse))
                .when(scrapperClient)
                .addLink(chatId, new AddLinkRequest(unCorrectUrl, tags));

        trackLinkService.addTagsAndFinish(userContext, update);

        Mockito.verify(telegramBotUtils, Mockito.times(1)).sendMessage(update, BAD_REQUEST_DESCRIPTION);
    }

    @Test
    void addTagsAndFinish_whenLinkAlreadyTracks_thenSendMessageAboutTracking() {
        UserContext userContext = new UserContext(1L);
        userContext.setState(BotState.WAITING_FOR_TAGS);
        String correctUrl = "https://github.com/user/repo";
        userContext.setUlr(correctUrl);
        String LINK_ALREADY_TRACKED_DESCRIPTION = "Ссылка уже отслеживается";
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        Long chatId = 1L;
        String text = "tag1, tag2";
        List<String> tags = List.of("tag1", "tag2");
        ApiErrorResponse apiErrorResponse =
                new ApiErrorResponse(LINK_ALREADY_TRACKED_DESCRIPTION, "400", "", "", List.of());
        Update update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);
        Mockito.doThrow(new ScrapperApiException(apiErrorResponse))
                .when(scrapperClient)
                .addLink(chatId, new AddLinkRequest(correctUrl, tags));

        trackLinkService.addTagsAndFinish(userContext, update);

        Mockito.verify(telegramBotUtils, Mockito.times(1)).sendMessage(update, LINK_ALREADY_TRACKED_DESCRIPTION);
    }
}
