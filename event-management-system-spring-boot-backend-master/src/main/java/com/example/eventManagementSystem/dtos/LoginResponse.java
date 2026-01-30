package com.example.eventManagementSystem.dtos;

public class LoginResponse {

    private String token;
    private String username;


    public void setUsername(String username) {
        this.username = username;
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
