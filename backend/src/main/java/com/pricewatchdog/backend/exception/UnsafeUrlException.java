package com.pricewatchdog.backend.exception;

public class UnsafeUrlException extends RuntimeException{

    String message;

    public UnsafeUrlException(String message){
        super(message);
    }
}
