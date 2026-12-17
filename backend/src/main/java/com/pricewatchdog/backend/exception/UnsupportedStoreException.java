package com.pricewatchdog.backend.exception;

public class UnsupportedStoreException extends RuntimeException {

    public UnsupportedStoreException() {
        super("We can't track this store yet. Use a product page from Amazon, Target, Walmart or eBay.");
    }
}
