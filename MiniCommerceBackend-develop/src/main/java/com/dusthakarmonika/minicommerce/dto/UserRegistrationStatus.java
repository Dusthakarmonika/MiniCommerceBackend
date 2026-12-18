package com.dusthakarmonika.minicommerce.dto;

public enum UserRegistrationStatus {
   
    SUCCESS("User registered successfully"),
    FAILURE("User registration failed");

    private final String message;

    UserRegistrationStatus(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
