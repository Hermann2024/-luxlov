package com.luxlov.matching.dto;

import jakarta.validation.constraints.NotNull;

public class UnmatchRequest {
    
    @NotNull(message = "L'ID de l'utilisateur à unmatch est obligatoire")
    private Long targetUserId;
    
    // Getters et Setters
    public Long getTargetUserId() { return targetUserId; }
    public void setTargetUserId(Long targetUserId) { this.targetUserId = targetUserId; }
} 