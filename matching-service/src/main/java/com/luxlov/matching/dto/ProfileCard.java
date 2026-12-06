package com.luxlov.matching.dto;

import java.util.ArrayList;
import java.util.List;

public class ProfileCard {
    private Long id;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String gender = "FEMALE";
    private String city;
    private String country = "France";
    private String bio;
    private String occupation;
    private String profilePicture;
    private List<String> photos = new ArrayList<>();
    /** Versions volontairement floues / masquées avant match */
    private List<String> blurredPhotos = new ArrayList<>();
    private List<String> interests = new ArrayList<>();
    private boolean verified;
    private boolean online;
    private int distanceKm;
    private Double latitude;
    private Double longitude;
    /** true = le client doit flouter / n'afficher que blurredPhotos */
    private boolean photosLocked = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }

    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    public List<String> getPhotos() { return photos; }
    public void setPhotos(List<String> photos) { this.photos = photos; }

    public List<String> getBlurredPhotos() { return blurredPhotos; }
    public void setBlurredPhotos(List<String> blurredPhotos) { this.blurredPhotos = blurredPhotos; }

    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }

    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public boolean isPhotosLocked() { return photosLocked; }
    public void setPhotosLocked(boolean photosLocked) { this.photosLocked = photosLocked; }
}
