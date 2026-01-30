package com.nhnacademy.server.session;

import com.nhnacademy.server.net.ClientSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private final Map<String, ClientSession> sessionsById = new ConcurrentHashMap<>();
    private final Map<String, String> sessionIdByUserId = new ConcurrentHashMap<>();

    public boolean isUserOnline(String userId) {
        return sessionIdByUserId.containsKey(userId);
    }

    public void put(String sessionId, String userId, ClientSession session) {
        sessionsById.put(sessionId, session);
        sessionIdByUserId.put(userId, sessionId);
    }

    public ClientSession getBySessionId(String sessionId) {
        return sessionsById.get(sessionId);
    }

    public void removeBySessionId(String sessionId) {
        ClientSession s = sessionsById.remove(sessionId);
        if (s != null && s.getUserId() != null) {
            sessionIdByUserId.remove(s.getUserId());
        }
    }
}
