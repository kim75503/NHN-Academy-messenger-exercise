package com.nhnacademy.state;

public class ClientSession {
    private String userId;
    private String sessionId;

    public boolean isLoggedIn(){
        return sessionId != null;
    }

    public String getUserId() { return userId;}
    public String getSessionId() {return sessionId;}

    public void login(String userId, String sessionId){
        this.userId = userId;
        this.sessionId = sessionId;
    }

    public void logout(){
        this.userId = null;
        this.sessionId = null;
    }

}
