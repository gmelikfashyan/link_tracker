package backend.academy.linktracker.bot.command.exception;

import backend.academy.linktracker.bot.DTO.ApiErrorResponse;
import java.io.Serial;
import lombok.Getter;

@Getter
public class ScrapperApiException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    private final transient ApiErrorResponse apiErrorResponse;

    public ScrapperApiException(ApiErrorResponse apiErrorResponse) {
        super(apiErrorResponse.description());
        this.apiErrorResponse = apiErrorResponse;
    }
}
