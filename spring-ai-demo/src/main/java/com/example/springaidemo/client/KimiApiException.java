package com.example.springaidemo.client;

public class KimiApiException extends Exception {
    public KimiApiException(String message) {
        super(message);
    }

    public KimiApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
