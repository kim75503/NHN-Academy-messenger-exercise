package com.nhnacademy.DTO;

public class AuthRequest {
    private String sessionId; // API 로그인에서 받은 sessionId

    public AuthRequest() {}
    public AuthRequest(String sessionId) { this.sessionId = sessionId; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
