package backend.academy.linktracker.bot.command.impl;

import static org.junit.jupiter.api.Assertions.*;

import backend.academy.linktracker.bot.TestUpdateFactory;
import backend.academy.linktracker.bot.command.CommandRepository;
import backend.academy.linktracker.bot.command.annotation.Command;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HelpCommandTest {

    @Mock
    private TelegramBotUtils telegramBotUtils;

    @Mock
    private CommandRepository commandRepository;

    @InjectMocks
    private HelpCommand helpCommand;

    @Mock
    private Command start;

    @Mock
    private Command help;

    @BeforeEach
    void setUp() {
        Mockito.doReturn("start").when(start).name();
        Mockito.doReturn("Начало работы").when(start).description();
        Mockito.doReturn("help").when(help).name();
        Mockito.doReturn("Список доступных команд").when(help).description();

        Mockito.doReturn(List.of(help, start)).when(commandRepository).getCommandsMeta();
    }

    @Test
    void checkHelpCommand_whenUpdateReceived_thenSendMessageWithListOfCommands() {
        // Arrange
        long updateId = 1;
        long messageId = 2;
        long fromId = 3;
        String firstName = "John";
        String username = "john";
        long chatId = 4;
        String text = "/help";
        Update update = TestUpdateFactory.createUpdate(updateId, messageId, fromId, firstName, username, chatId, text);
        String expectedMessage = """
        /help - Список доступных команд
        /start - Начало работы
        """;

        helpCommand.execute(update);

        Mockito.verify(telegramBotUtils).sendMessage(update, expectedMessage);
        Mockito.verifyNoMoreInteractions(telegramBotUtils);
    }
}
