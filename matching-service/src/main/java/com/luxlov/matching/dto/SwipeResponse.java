package com.luxlov.matching.dto;

public class SwipeResponse {

    private boolean isMatch;
    private ProfileCard matchedUser;
    private String message;
    private boolean success;

    public SwipeResponse() {}

    public SwipeResponse(boolean isMatch, ProfileCard matchedUser, String message, boolean success) {
        this.isMatch = isMatch;
        this.matchedUser = matchedUser;
        this.message = message;
        this.success = success;
    }

    public boolean isMatch() { return isMatch; }
    public void setMatch(boolean match) { isMatch = match; }

    public ProfileCard getMatchedUser() { return matchedUser; }
    public void setMatchedUser(ProfileCard matchedUser) { this.matchedUser = matchedUser; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}
