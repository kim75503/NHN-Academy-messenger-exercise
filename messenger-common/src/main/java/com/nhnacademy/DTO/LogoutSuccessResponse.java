package com.nhnacademy.DTO;

public class LogoutSuccessResponse {
    private String message;

    public LogoutSuccessResponse() {}
    public LogoutSuccessResponse(String message) { this.message = message; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
