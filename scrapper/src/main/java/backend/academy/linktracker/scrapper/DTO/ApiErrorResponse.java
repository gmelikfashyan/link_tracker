package backend.academy.linktracker.scrapper.DTO;

import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;

public record ApiErrorResponse(
        String description, String code, String exceptionName, String exceptionMessage, List<String> stacktrace) {
    public ApiErrorResponse(String description, HttpStatus status, Exception ex) {
        this(
                description,
                String.valueOf(status.value()),
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                Arrays.stream(ex.getStackTrace())
                        .limit(10)
                        .map(StackTraceElement::toString)
                        .toList());
    }
}
