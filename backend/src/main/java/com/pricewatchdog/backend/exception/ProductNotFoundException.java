package com.pricewatchdog.backend.exception;

public class ProductNotFoundException extends RuntimeException{

    ProductNotFoundException(){
        super("Product Not Found!");
    }
}
