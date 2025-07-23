package com.luxlov.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class EmailVerificationRequest {
    
    @NotBlank(message = "Le code de vérification est obligatoire")
    private String verificationCode;
    
    @NotBlank(message = "L'email est obligatoire")
    private String email;
    
    // Getters et Setters
    public String getVerificationCode() { return verificationCode; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
} 