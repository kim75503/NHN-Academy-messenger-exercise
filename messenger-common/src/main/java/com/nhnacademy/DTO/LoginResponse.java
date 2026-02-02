package com.nhnacademy.DTO;

public class LoginResponse {
    private String message;   // "ok", "duplicate name" 등
    private String sessionId; // 서버가 부여 (또는 기존 유지)
    public LoginResponse() {}
    public LoginResponse(String message, String sessionId) {
        this.message = message;
        this.sessionId = sessionId;
    }
    public String getMessage() { return message; }
    public String getSessionId() { return sessionId; }

    public void setMessage(String message) { this.message = message; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}