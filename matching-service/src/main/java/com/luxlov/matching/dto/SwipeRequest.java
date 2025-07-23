package com.luxlov.matching.dto;

import jakarta.validation.constraints.NotNull;

public class SwipeRequest {
    
    @NotNull(message = "L'ID de l'utilisateur cible est obligatoire")
    private Long targetUserId;
    
    @NotNull(message = "Le type de swipe est obligatoire")
    private SwipeType swipeType;
    
    // Getters et Setters
    public Long getTargetUserId() { return targetUserId; }
    public void setTargetUserId(Long targetUserId) { this.targetUserId = targetUserId; }
    
    public SwipeType getSwipeType() { return swipeType; }
    public void setSwipeType(SwipeType swipeType) { this.swipeType = swipeType; }
    
    public enum SwipeType {
        LIKE, DISLIKE, SUPER_LIKE
    }
} 