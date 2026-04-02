package backend.academy.linktracker.bot.command.exception;

import java.io.Serial;

public class CommandDuplicateException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public CommandDuplicateException(String commandName, Class<?> existing, Class<?> duplicate) {
        super("Duplicate command: %s, existing class: %s, duplicated class: %s"
                .formatted(commandName, existing, duplicate));
    }
}
