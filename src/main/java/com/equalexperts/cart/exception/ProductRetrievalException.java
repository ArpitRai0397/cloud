package com.equalexperts.cart.exception;

public class ProductRetrievalException extends RuntimeException{

    public ProductRetrievalException(String message){
        super(message);
    }

    public ProductRetrievalException(String message, Throwable cause) {
        super(message, cause);
    }
}
