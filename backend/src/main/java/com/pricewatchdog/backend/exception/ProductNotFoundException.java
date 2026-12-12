package com.pricewatchdog.backend.exception;

public class ProductNotFoundException extends RuntimeException{

    public ProductNotFoundException(){
        super("Product Not Found!");
    }
}
