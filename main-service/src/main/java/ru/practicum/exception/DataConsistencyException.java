package ru.practicum.exception;

public class DataConsistencyException extends RuntimeException {
    public DataConsistencyException(String message) {
        super(message);
    }
}
