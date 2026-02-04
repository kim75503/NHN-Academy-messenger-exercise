package com.nhnacademy.auth;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private  final Map<String, String> sessionToUser = new ConcurrentHashMap<>();

    public String createSession(String userId){
        String sessionID = UUID.randomUUID().toString();
        sessionToUser.put(sessionID, userId);
        return sessionID;
    }

    public boolean isValid(String sessionId){
        return sessionId != null && sessionToUser.containsKey(sessionId);
    }

    public String userIdOf(String sessionId){
        return sessionToUser.get(sessionId);
    }

    public void invalidate(String sessionId){
        if(sessionId != null) sessionToUser.remove(sessionId);
    }
}
