package com.nhnacademy.DTO;

public class LogoutRequest {
    private String sessionId; // header에도 있지만 data에도 두면 구현이 쉬움(팀 규칙 따라)
    public LogoutRequest() {}
    public LogoutRequest(String sessionId) { this.sessionId = sessionId; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
