package com.nhnacademy.session;

import lombok.Getter;

public class SessionManager {
    private static SessionManager instance;

    @Getter
    private String sessionId; //

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // 이 메서드가 없어서 에러가 발생한 것입니다!
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public boolean isLoggedIn() {
        return sessionId != null;
    }
}