package backend.academy.linktracker.bot.command.impl;

import backend.academy.linktracker.bot.TestUpdateFactory;
import backend.academy.linktracker.bot.clients.ScrapperClient;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StartCommandTest {
    @Mock
    private ScrapperClient scrapperClient;

    @Mock
    private TelegramBotUtils telegramBotUtils;

    @InjectMocks
    private StartCommand startCommand;

    @Test
    void checkStartCommand_whenUpdateReceived_thenSendMessage() {
        // Arrange
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        long chatId = 4;
        String text = "/start";
        Update update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);
        String message = StartCommand.START_COMMAND_MESSAGE.formatted(firstName);

        startCommand.execute(update);

        Mockito.verify(telegramBotUtils).sendMessage(update, message);
        Mockito.verifyNoMoreInteractions(telegramBotUtils);
    }
}
