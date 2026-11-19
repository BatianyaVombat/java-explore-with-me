package ru.practicum.exception;

import java.time.LocalDateTime;
import java.util.List;

public class ApiError {
    private List<String> errors;
    private String message;
    private String reason;
    private HttpStatus status;
    private LocalDateTime timestamp;
}
