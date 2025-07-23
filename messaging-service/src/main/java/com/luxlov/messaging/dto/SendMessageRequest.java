package com.luxlov.messaging.dto;

import com.luxlov.common.model.Message;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SendMessageRequest {
    
    @NotNull(message = "L'ID du match est obligatoire")
    private Long matchId;
    
    @NotBlank(message = "Le contenu du message est obligatoire")
    private String content;
    
    @NotNull(message = "Le type de message est obligatoire")
    private Message.MessageType type = Message.MessageType.TEXT;
    
    private String mediaUrl;
    
    // Getters et Setters
    public Long getMatchId() { return matchId; }
    public void setMatchId(Long matchId) { this.matchId = matchId; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public Message.MessageType getType() { return type; }
    public void setType(Message.MessageType type) { this.type = type; }
    
    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
} 