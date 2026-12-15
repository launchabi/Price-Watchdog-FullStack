package com.pricewatchdog.backend.exception;

public class SerpApiUnavailableException extends RuntimeException {

    public SerpApiUnavailableException(String message) {
        super(message);
    }
}
