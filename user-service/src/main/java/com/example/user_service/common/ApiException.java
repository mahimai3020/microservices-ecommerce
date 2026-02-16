package com.example.user_service.common;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}