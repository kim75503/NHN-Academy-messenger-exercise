package com.nhnacademy.DTO;

public class LoginSuccessResponse {
    private String userId;
    private String sessionId;
    private String message;

    public LoginSuccessResponse() {}

    public LoginSuccessResponse(String userId, String sessionId, String message) {
        this.userId = userId;
        this.sessionId = sessionId;
        this.message = message;
    }

    public String getUserId() { return userId; }
    public String getSessionId() { return sessionId; }
    public String getMessage() { return message; }

    public void setUserId(String userId) { this.userId = userId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public void setMessage(String message) { this.message = message; }
}
