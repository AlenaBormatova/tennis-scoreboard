package com.meow.exception;

import com.meow.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    // TODO: Набор обрабатываемых исключений неполный.
        // Стоит добавить общий обработчик для других непредвиденных ошибок (Exception),
        // чтобы клиент никогда не получал stack trace.

    // Методы для PlayerNotInMatchException, IllegalArgumentException и SamePlayerNamesException
        // возвращают одинаковый статус (400 Bad Request) и одинаково формируют ответ —
        // их можно объединить в один @ExceptionHandler с массивом классов исключений.

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(ResponseStatusException exception) {
        ErrorResponse response = new ErrorResponse(exception.getReason());

        return ResponseEntity.status(exception.getStatusCode()).body(response);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();

        String message = fieldErrors.stream()

                // getDefaultMessage возвращает только текст сообщения без имени поля —
                    // вместо этого можно возвращать что-то вроде field + ": " + message.
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        return new ErrorResponse(message);
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(MatchNotFoundException.class)
    public ErrorResponse handleMatchNotFoundException(MatchNotFoundException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(PlayerNotInMatchException.class)
    public ErrorResponse handlePlayerNotInMatchException(PlayerNotInMatchException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(MatchAlreadyOverException.class)
    public ErrorResponse handleMatchAlreadyOverException(MatchAlreadyOverException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public ErrorResponse handleIllegalArgumentException(IllegalArgumentException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ErrorResponse handleMethodArgumentTypeMismatchException() {
        return new ErrorResponse("Invalid request parameter value");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ErrorResponse handleHttpMessageNotReadableException() {
        return new ErrorResponse("Invalid request body");
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(DataAccessException.class)
    public ErrorResponse handleDataAccessException(DataAccessException exception) {
        log.error("Database access error", exception);
        return new ErrorResponse("Database access error");
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(SamePlayerNamesException.class)
    public ErrorResponse handleSamePlayerNamesException(SamePlayerNamesException exception) {
        return new ErrorResponse(exception.getMessage());
    }
}