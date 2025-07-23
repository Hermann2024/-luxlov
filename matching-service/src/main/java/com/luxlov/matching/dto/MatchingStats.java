package com.luxlov.matching.dto;

public class MatchingStats {
    
    private int totalLikes;
    private int totalDislikes;
    private int totalMatches;
    private int totalSuperLikes;
    private int remainingSuperLikes;
    
    public MatchingStats() {}
    
    public MatchingStats(int totalLikes, int totalDislikes, int totalMatches, 
                        int totalSuperLikes, int remainingSuperLikes) {
        this.totalLikes = totalLikes;
        this.totalDislikes = totalDislikes;
        this.totalMatches = totalMatches;
        this.totalSuperLikes = totalSuperLikes;
        this.remainingSuperLikes = remainingSuperLikes;
    }
    
    // Getters et Setters
    public int getTotalLikes() { return totalLikes; }
    public void setTotalLikes(int totalLikes) { this.totalLikes = totalLikes; }
    
    public int getTotalDislikes() { return totalDislikes; }
    public void setTotalDislikes(int totalDislikes) { this.totalDislikes = totalDislikes; }
    
    public int getTotalMatches() { return totalMatches; }
    public void setTotalMatches(int totalMatches) { this.totalMatches = totalMatches; }
    
    public int getTotalSuperLikes() { return totalSuperLikes; }
    public void setTotalSuperLikes(int totalSuperLikes) { this.totalSuperLikes = totalSuperLikes; }
    
    public int getRemainingSuperLikes() { return remainingSuperLikes; }
    public void setRemainingSuperLikes(int remainingSuperLikes) { this.remainingSuperLikes = remainingSuperLikes; }
} 