package com.example.springai.exceptions;

public class OpenAIChatException extends RuntimeException {

    public OpenAIChatException(String message) {
        super(message);
    }

    public OpenAIChatException(String message, Throwable cause) {
        super(message, cause);
    }
}
