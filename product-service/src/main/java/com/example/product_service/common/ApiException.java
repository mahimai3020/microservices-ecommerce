package com.example.product_service.common;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
