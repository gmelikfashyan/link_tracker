package backend.academy.linktracker.bot.command.impl;

import backend.academy.linktracker.bot.DTO.LinkResponse;
import backend.academy.linktracker.bot.DTO.ListLinksResponse;
import backend.academy.linktracker.bot.TestUpdateFactory;
import backend.academy.linktracker.bot.clients.ScrapperClient;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import io.perfmark.Link;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ListCommandTest {

    @Mock
    private ScrapperClient scrapperClient;

    @Mock
    private TelegramBotUtils telegramBotUtils;

    @InjectMocks
    private ListCommand listCommand;

    private Update update;

    @BeforeEach
    void setUp() {
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        long chatId = 4;
        String text = "/list";
        update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);

    }

    @Test
    public void getAllLinks_whenLinksExist_thenSendMessageWithActiveLinks() {
        //Arrange
        List<LinkResponse> linkResponseList = List.of(new LinkResponse(1L, "https://github.com/gmelikfashyan/next_news/", List.of()),
            new LinkResponse(2L, "https://github.com/gmelikfashyan/some_repo2/", List.of()));
        ListLinksResponse listLinksResponse = new ListLinksResponse(linkResponseList, linkResponseList.size());
        List<String> tags = List.of();
        String messageText = listLinksResponse.toString();
        Mockito.doReturn(listLinksResponse).when(scrapperClient).getAllLinks(update.message().chat().id(), tags);

        //Act
        listCommand.execute(update);

        //Assert
        Mockito.verify(telegramBotUtils, Mockito.times(1)).sendMessage(update, messageText);
    }

    @Test
    public void getAllLinks_whenNoActiveLinks_thenSendStandardNoLinksMessage() {
        //Arrange
        ListLinksResponse listLinksResponse = new ListLinksResponse(List.of(), 0);
        List<String> tags = List.of();
        String messageText = "Пока что у Вас нет отслеживаемых ссылок";
        Mockito.doReturn(listLinksResponse).when(scrapperClient).getAllLinks(update.message().chat().id(), tags);

        //Act
        listCommand.execute(update);

        //Assert
        Mockito.verify(telegramBotUtils, Mockito.times(1)).sendMessage(update, messageText);
    }

}
