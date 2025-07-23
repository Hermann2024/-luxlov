package com.luxlov.messaging.dto;

public class UnreadCountResponse {
    
    private int totalUnread;
    private int unreadByMatchId;
    
    public UnreadCountResponse() {}
    
    public UnreadCountResponse(int totalUnread, int unreadByMatchId) {
        this.totalUnread = totalUnread;
        this.unreadByMatchId = unreadByMatchId;
    }
    
    // Getters et Setters
    public int getTotalUnread() { return totalUnread; }
    public void setTotalUnread(int totalUnread) { this.totalUnread = totalUnread; }
    
    public int getUnreadByMatchId() { return unreadByMatchId; }
    public void setUnreadByMatchId(int unreadByMatchId) { this.unreadByMatchId = unreadByMatchId; }
} 