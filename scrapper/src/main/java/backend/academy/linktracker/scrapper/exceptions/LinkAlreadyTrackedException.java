package backend.academy.linktracker.scrapper.exceptions;

public class LinkAlreadyTrackedException extends RuntimeException {
    public LinkAlreadyTrackedException(String uri, Long TgChatId) {
        super("String with uri " + uri + " is already being tracked by Chat with id " + TgChatId);
    }
}
