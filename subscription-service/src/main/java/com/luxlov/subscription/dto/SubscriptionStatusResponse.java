package com.luxlov.subscription.dto;

import com.luxlov.common.model.User;

public class SubscriptionStatusResponse {
    private boolean active;
    private String message;
    private User.SubscriptionType type;
    private String expiryDate;

    public SubscriptionStatusResponse() {}

    public SubscriptionStatusResponse(boolean active, String message, User.SubscriptionType type, String expiryDate) {
        this.active = active;
        this.message = message;
        this.type = type;
        this.expiryDate = expiryDate;
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public User.SubscriptionType getType() { return type; }
    public void setType(User.SubscriptionType type) { this.type = type; }
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
}
