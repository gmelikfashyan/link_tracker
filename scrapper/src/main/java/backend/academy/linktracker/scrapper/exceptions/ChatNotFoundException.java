package backend.academy.linktracker.scrapper.exceptions;

public class ChatNotFoundException extends RuntimeException {
    public ChatNotFoundException(Long TgChatId) {
        super("Chat with id " + TgChatId + " not found");
    }
}
