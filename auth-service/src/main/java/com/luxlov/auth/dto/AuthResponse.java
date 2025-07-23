package com.luxlov.auth.dto;

import com.luxlov.common.model.User;

public class AuthResponse {
    
    private String token;
    private String refreshToken;
    private User user;
    private String message;
    private boolean success;
    
    public AuthResponse() {}
    
    public AuthResponse(String token, String refreshToken, User user, String message, boolean success) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.user = user;
        this.message = message;
        this.success = success;
    }
    
    // Getters et Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
} 