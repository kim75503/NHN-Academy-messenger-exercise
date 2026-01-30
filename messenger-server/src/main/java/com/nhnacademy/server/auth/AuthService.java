package com.nhnacademy.server.auth;

public class AuthService {
    public boolean validate(String userId, String password) {
        // TODO: 나중에 유저 저장소로 바꾸기
        return "marco".equals(userId) && "nhnacademy123".equals(password);
    }
}
