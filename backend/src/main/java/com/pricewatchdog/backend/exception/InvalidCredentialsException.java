package com.pricewatchdog.backend.exception;

public class InvalidCredentialsException extends RuntimeException{

    public InvalidCredentialsException(){
        super("Invalid Email or Password");
    }
}
