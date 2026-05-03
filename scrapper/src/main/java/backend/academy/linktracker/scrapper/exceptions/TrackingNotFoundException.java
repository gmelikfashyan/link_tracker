package backend.academy.linktracker.scrapper.exceptions;

import java.io.Serial;

public class TrackingNotFoundException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public TrackingNotFoundException(String uri, Long TgChatId) {
        super("Link with uri " + uri + " is not tracked by chat with id " + TgChatId);
    }
}
