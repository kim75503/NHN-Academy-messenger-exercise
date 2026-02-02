package com.nhnacademy.DTO;

public class AuthSuccessResponse {
    private String userId;
    private String message;

    public AuthSuccessResponse() {}
    public AuthSuccessResponse(String userId, String message) {
        this.userId = userId;
        this.message = message;
    }

    public String getUserId() { return userId; }
    public String getMessage() { return message; }

    public void setUserId(String userId) { this.userId = userId; }
    public void setMessage(String message) { this.message = message; }
}
