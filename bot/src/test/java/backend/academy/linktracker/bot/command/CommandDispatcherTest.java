package backend.academy.linktracker.bot.command;

import static org.junit.jupiter.api.Assertions.*;

import backend.academy.linktracker.bot.TestUpdateFactory;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommandDispatcherTest {
    @Mock
    private CommandRepository commandRepository;

    @Mock
    private TelegramBotUtils telegramBotUtils;

    @InjectMocks
    private CommandDispatcher commandDispatcher;

    @Test
    void checkUnknownMCommandMethodCall_whenUnknownCommandReceived_thenSendDefaultMessage() {
        // Arrange
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        long chatId = 4;
        String text = "/unknownCommand";
        Update update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);

        commandDispatcher.dispatch(update);

        Mockito.verify(telegramBotUtils).responseToUnknownCommand(update);
    }
}
