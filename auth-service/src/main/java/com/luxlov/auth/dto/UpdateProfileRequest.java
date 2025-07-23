package com.luxlov.auth.dto;

import com.luxlov.common.model.User;
import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {
    
    @Size(max = 500, message = "La bio ne peut pas dépasser 500 caractères")
    private String bio;
    
    private String profilePicture;
    
    private Double latitude;
    private Double longitude;
    private String city;
    private String country;
    
    // Getters et Setters
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    
    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
    
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
} 