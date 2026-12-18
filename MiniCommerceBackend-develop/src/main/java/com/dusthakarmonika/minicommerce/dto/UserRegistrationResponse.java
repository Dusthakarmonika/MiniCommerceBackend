package com.dusthakarmonika.minicommerce.dto;

public class UserRegistrationResponse {


    private UserRegistrationStatus status;
    private String message;
    private String username;
    private String email;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(UserRegistrationStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
