package com.task8.limit.exception;

public class LimitException extends RuntimeException {

    public LimitException(String message) {
        super(message);
    }

    public LimitException(String message, Throwable cause) {
        super(message, cause);
    }
}