package backend.academy.linktracker.scrapper.exceptions;

import java.io.Serial;

public class ChatNotFoundException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ChatNotFoundException(Long TgChatId) {
        super("Chat with id " + TgChatId + " not found");
    }
}
