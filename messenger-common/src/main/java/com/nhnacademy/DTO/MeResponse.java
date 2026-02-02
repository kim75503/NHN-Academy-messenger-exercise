package com.nhnacademy.DTO;

public class MeResponse {
    private String userId;

    public MeResponse() {}
    public MeResponse(String userId) { this.userId = userId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
