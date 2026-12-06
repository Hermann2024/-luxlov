package com.luxlov.messaging.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "match_sessions", indexes = {
        @Index(name = "idx_session_human", columnList = "humanUserId"),
        @Index(name = "idx_session_profile", columnList = "profileId")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_session_human_profile", columnNames = {"humanUserId", "profileId"})
})
public class MatchSession {

    @Id
    private Long matchId;

    @Column(nullable = false)
    private Long humanUserId;

    @Column(nullable = false)
    private Long profileId;

    private String firstName;
    private String occupation;
    private String city;
    private String bio;
    private String interests;
    private String profilePicture;

    private LocalDateTime matchedAt;
    private boolean aiBootstrapped;

    @PrePersist
    protected void onCreate() {
        if (matchedAt == null) {
            matchedAt = LocalDateTime.now();
        }
    }

    public Long getMatchId() { return matchId; }
    public void setMatchId(Long matchId) { this.matchId = matchId; }

    public Long getHumanUserId() { return humanUserId; }
    public void setHumanUserId(Long humanUserId) { this.humanUserId = humanUserId; }

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }

    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    public LocalDateTime getMatchedAt() { return matchedAt; }
    public void setMatchedAt(LocalDateTime matchedAt) { this.matchedAt = matchedAt; }

    public boolean isAiBootstrapped() { return aiBootstrapped; }
    public void setAiBootstrapped(boolean aiBootstrapped) { this.aiBootstrapped = aiBootstrapped; }
}
