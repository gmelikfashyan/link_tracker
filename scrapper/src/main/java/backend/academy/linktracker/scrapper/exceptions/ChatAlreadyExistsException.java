package backend.academy.linktracker.scrapper.exceptions;

import java.io.Serial;

public class ChatAlreadyExistsException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ChatAlreadyExistsException(Long tgChatId) {
        super("Chat with id " + tgChatId + " already exists");
    }
}
