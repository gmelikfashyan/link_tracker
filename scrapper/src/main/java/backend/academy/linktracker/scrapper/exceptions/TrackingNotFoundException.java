package backend.academy.linktracker.scrapper.exceptions;

public class TrackingNotFoundException extends RuntimeException {
    public TrackingNotFoundException(String uri, Long TgChatId) {

        super("Link with uri " + uri + " is not tracked by chat with id " + TgChatId);
    }
}
