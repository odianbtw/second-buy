package com.test.secondbuy.exception;

public class DataConflictException extends RuntimeException {
    private Throwable cause;
    public DataConflictException(String message) {
        super(message);
    }
    public DataConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
