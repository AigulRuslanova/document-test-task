package com.example.document.exception;

public class ConflictException extends RuntimeException{
    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
