package backend.academy.linktracker.bot.command.exception;

import backend.academy.linktracker.bot.DTO.ApiErrorResponse;
import lombok.Getter;

@Getter
public class ScrapperApiException extends RuntimeException {
    private final ApiErrorResponse apiErrorResponse;
    public ScrapperApiException(ApiErrorResponse apiErrorResponse) {
        super(apiErrorResponse.description());
        this.apiErrorResponse = apiErrorResponse;
    }
}
