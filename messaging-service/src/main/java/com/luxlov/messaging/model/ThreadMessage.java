package com.luxlov.messaging.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Message de chat sans FK cross-DB (auth / matching).
 * matchId = id du profil démo (201–260) pour Veloura.
 */
@Entity
@Table(name = "thread_messages", indexes = {
        @Index(name = "idx_thread_match", columnList = "matchId"),
        @Index(name = "idx_thread_sent", columnList = "sentAt")
})
public class ThreadMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long matchId;

    @Column(nullable = false)
    private Long senderId;

    private String senderName;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 20)
    private String type = "TEXT";

    @Column(columnDefinition = "TEXT")
    private String mediaUrl;

    @Column(length = 20)
    private String status = "SENT";

    private LocalDateTime sentAt;

    private LocalDateTime readAt;

    @PrePersist
    protected void onCreate() {
        if (sentAt == null) {
            sentAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMatchId() { return matchId; }
    public void setMatchId(Long matchId) { this.matchId = matchId; }

    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public LocalDateTime getReadAt() { return readAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
}
