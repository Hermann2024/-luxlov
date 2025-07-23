package com.luxlov.messaging.dto;

import com.luxlov.common.model.Match;
import com.luxlov.common.model.User;

public class ConversationResponse {
    
    private Long matchId;
    private User otherUser;
    private String lastMessage;
    private String lastMessageTime;
    private int unreadCount;
    private Match.MatchStatus status;
    
    public ConversationResponse() {}
    
    public ConversationResponse(Long matchId, User otherUser, String lastMessage, 
                               String lastMessageTime, int unreadCount, Match.MatchStatus status) {
        this.matchId = matchId;
        this.otherUser = otherUser;
        this.lastMessage = lastMessage;
        this.lastMessageTime = lastMessageTime;
        this.unreadCount = unreadCount;
        this.status = status;
    }
    
    // Getters et Setters
    public Long getMatchId() { return matchId; }
    public void setMatchId(Long matchId) { this.matchId = matchId; }
    
    public User getOtherUser() { return otherUser; }
    public void setOtherUser(User otherUser) { this.otherUser = otherUser; }
    
    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }
    
    public String getLastMessageTime() { return lastMessageTime; }
    public void setLastMessageTime(String lastMessageTime) { this.lastMessageTime = lastMessageTime; }
    
    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }
    
    public Match.MatchStatus getStatus() { return status; }
    public void setStatus(Match.MatchStatus status) { this.status = status; }
} 