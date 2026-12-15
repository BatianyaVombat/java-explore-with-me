package ru.practicum.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;


@RestControllerAdvice
public class GlobalExceptionHandler {
    public static final String BAD_REQUEST_400 = "Некорректные данные запроса";
    public static final String NOT_FOUND_404 = "Запрашиваемые данные не найдены";
    public static final String CONFLICT_409 = "Запрос не может быть выполнен из-за конфликта" +
            " с текущим состоянием ресурса";
    public static final String INTERNAL_SERVER_ERROR_500 = "Внутренняя ошибка сервера";

    @ExceptionHandler(BadRequestException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<ApiError> handleBadRequest(BadRequestException e) {
        ApiError error = ApiError.builder()
                .errors(List.of())
                .message(e.getMessage())
                .status(HttpStatus.BAD_REQUEST.name())
                .reason(BAD_REQUEST_400)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(NotFoundException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<ApiError> handleNotFound(NotFoundException e) {
        ApiError error = ApiError.builder()
                .errors(List.of())
                .message(e.getMessage())
                .status(HttpStatus.NOT_FOUND.name())
                .reason(NOT_FOUND_404)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DataConsistencyException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<ApiError> handleDataConsistency(DataConsistencyException e) {
        ApiError error = ApiError.builder()
                .errors(List.of())
                .message(e.getMessage())
                .status(HttpStatus.CONFLICT.name())
                .reason(CONFLICT_409)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(Exception.class)
    @SuppressWarnings("unused")
    public ResponseEntity<ApiError> handleInternalServerError(Exception e) {
        ApiError error = ApiError.builder()
                .errors(List.of())
                .message("Произошла непредвиденная ошибка")
                .status(HttpStatus.INTERNAL_SERVER_ERROR.name())
                .reason(INTERNAL_SERVER_ERROR_500)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        List<String> errors = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> "Field: " + fe.getField() + ". Error: " + fe.getDefaultMessage()
                        + ". Value: " + fe.getRejectedValue())
                .toList();

        ApiError error = ApiError.builder()
                .errors(errors)
                .message("Ошибка валидации данных")
                .status(HttpStatus.BAD_REQUEST.name())
                .reason(BAD_REQUEST_400) // твоя константа
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException e) {
        List<String> errors = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();

        ApiError error = ApiError.builder()
                .errors(errors)
                .message("Ошибка валидации параметров запроса")
                .status(HttpStatus.BAD_REQUEST.name())
                .reason(BAD_REQUEST_400)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @SuppressWarnings("unused")
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException e) {
        ApiError error = ApiError.builder()
                .errors(List.of())
                .message(e.getMessage())
                .status(HttpStatus.BAD_REQUEST.name())
                .reason(BAD_REQUEST_400)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
