package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.DTO.ApiErrorResponse;
import backend.academy.linktracker.scrapper.exceptions.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exceptions.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exceptions.TrackingNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final String CHAT_NOT_FOUND_DESCRIPTION = "Чат не существует";
    private static final String TRACKING_NOT_FOUND_DESCRIPTION = "Чат не существует или ссылка не найдена";
    private static final String LINK_ALREADY_TRACKED_DESCRIPTION = "Ссылка уже отслеживается";
    private static final String CHAT_ALREADY_EXISTS_DESCRIPTION = "Чат уже существует";
    private static final String BAD_REQUEST_DESCRIPTION = "Некорректные параметры запроса";

    @ExceptionHandler(ChatNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleChatNotFoundException(ChatNotFoundException ex) {
        return new ApiErrorResponse(
            CHAT_NOT_FOUND_DESCRIPTION,
            HttpStatus.NOT_FOUND,
            ex
        );
    }

    @ExceptionHandler(TrackingNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleTrackingNotFoundException(TrackingNotFoundException ex) {
        return new ApiErrorResponse(
            TRACKING_NOT_FOUND_DESCRIPTION,
            HttpStatus.NOT_FOUND,
            ex
        );
    }

    @ExceptionHandler(LinkAlreadyTrackedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleLinkAlreadyTrackedException(LinkAlreadyTrackedException ex) {
        return new ApiErrorResponse(
            LINK_ALREADY_TRACKED_DESCRIPTION,
            HttpStatus.CONFLICT,
            ex
        );
    }

    @ExceptionHandler(ChatAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleChatAlreadyExistsException(ChatAlreadyExistsException ex) {
        return new ApiErrorResponse(
            CHAT_ALREADY_EXISTS_DESCRIPTION,
            HttpStatus.CONFLICT,
            ex
        );
    }

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        HttpMessageNotReadableException.class,
        MissingServletRequestParameterException.class,
        Exception.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleNotValidParameters(Exception ex) {
        return new ApiErrorResponse(
            BAD_REQUEST_DESCRIPTION,
            HttpStatus.BAD_REQUEST,
            ex
        );
    }
}
