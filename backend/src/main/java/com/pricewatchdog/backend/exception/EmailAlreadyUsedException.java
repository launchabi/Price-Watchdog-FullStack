package com.pricewatchdog.backend.exception;

public class EmailAlreadyUsedException extends RuntimeException{
    public EmailAlreadyUsedException(){
        super("This email is already in use!");
    }

}
