package com.example.myapplication.data.model;

public class AuthResponse {
    private String token;
    private Long userId;
    private String email;
    private String firstName;
    private boolean manager;

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public boolean isManager() {
        return manager;
    }
}
