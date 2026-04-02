package backend.academy.linktracker.scrapper.exceptions;

public class ChatAlreadyExistsException extends RuntimeException {
    public ChatAlreadyExistsException(Long tgChatId) {
        super("Chat with id " + tgChatId + " already exists");
    }
}
