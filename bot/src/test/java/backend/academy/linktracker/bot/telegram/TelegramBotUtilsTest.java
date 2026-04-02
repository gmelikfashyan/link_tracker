package backend.academy.linktracker.bot.telegram;

import static org.junit.jupiter.api.Assertions.*;

import backend.academy.linktracker.bot.TestUpdateFactory;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TelegramBotUtilsTest {
    @Mock
    private TelegramBot bot;

    private TelegramBotUtils telegramBotUtils;

    @BeforeEach
    void setUp() {
        telegramBotUtils = Mockito.spy(new TelegramBotUtils(bot));
    }

    @Test
    void checkResponse_whenUnknownCommandReceived_thenSendDefaultMessage() {
        // Arrange
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        long chatId = 4;
        String text = "/unknownCommand";
        Update update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);
        String UNKNOWN_COMMAND_RESPONSE =
                "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд";

        telegramBotUtils.responseToUnknownCommand(update);

        Mockito.verify(telegramBotUtils).sendMessage(update, UNKNOWN_COMMAND_RESPONSE);
    }

    @Test
    void checkBotExecute_whenCommandReceived_thenCallBotExecuteWithValidChatIdAndMessage() {
        // Arrange
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        long chatId = 4;
        String text = "/unknownCommand";
        Update update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);
        String someMessage = "Сообщение для пользователя";

        telegramBotUtils.sendMessage(update, someMessage);
        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);

        Mockito.verify(bot).execute(captor.capture());
        SendMessage capturedMessage = captor.getValue();
        assertEquals(chatId, capturedMessage.getChatId());
        assertEquals(someMessage, capturedMessage.getText());
    }
}
