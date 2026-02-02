package com.nhnacademy.auth.store;


import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {
    private final Map<String, String> tokenToUserId = new ConcurrentHashMap<>();

    public void put(String token, String userId) {
        tokenToUserId.put(token, userId);
    }

    public String getUserId(String token) {
        return tokenToUserId.get(token);
    }

    public void remove(String token) {
        tokenToUserId.remove(token);
    }
}

