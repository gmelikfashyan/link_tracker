package backend.academy.linktracker.scrapper.exceptions;

import java.io.Serial;

public class LinkAlreadyTrackedException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public LinkAlreadyTrackedException(String uri, Long TgChatId) {
        super("String with uri " + uri + " is already being tracked by Chat with id " + TgChatId);
    }
}
