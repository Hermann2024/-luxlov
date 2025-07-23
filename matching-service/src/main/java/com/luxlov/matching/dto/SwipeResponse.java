package com.luxlov.matching.dto;

import com.luxlov.common.model.User;

public class SwipeResponse {
    
    private boolean isMatch;
    private User matchedUser;
    private String message;
    private boolean success;
    
    public SwipeResponse() {}
    
    public SwipeResponse(boolean isMatch, User matchedUser, String message, boolean success) {
        this.isMatch = isMatch;
        this.matchedUser = matchedUser;
        this.message = message;
        this.success = success;
    }
    
    // Getters et Setters
    public boolean isMatch() { return isMatch; }
    public void setMatch(boolean match) { isMatch = match; }
    
    public User getMatchedUser() { return matchedUser; }
    public void setMatchedUser(User matchedUser) { this.matchedUser = matchedUser; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
} 