package com.nhnacademy.auth.service;

import org.springframework.stereotype.Service;

@Service
public class AuthService {

    // TODO: 나중에 DB/파일로 바꿔도 됨
    public boolean validate(String userId, String password) {
        return "marco".equals(userId) && "nhnacademy123".equals(password);
    }
}