package com.luxlov.subscription.dto;

import com.luxlov.common.model.Subscription;

public class SubscriptionStatusResponse {
    private boolean active;
    private String message;
    private Subscription.SubscriptionType type;
    private String expiryDate;

    public SubscriptionStatusResponse() {}
    public SubscriptionStatusResponse(boolean active, String message, Subscription.SubscriptionType type, String expiryDate) {
        this.active = active;
        this.message = message;
        this.type = type;
        this.expiryDate = expiryDate;
    }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Subscription.SubscriptionType getType() { return type; }
    public void setType(Subscription.SubscriptionType type) { this.type = type; }
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
} 