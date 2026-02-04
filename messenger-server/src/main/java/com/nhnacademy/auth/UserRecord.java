package com.nhnacademy.auth;


import lombok.Getter;

@Getter
public class UserRecord {
    private final String userId;
    private final String password;
    private final String name;

    public UserRecord(String userId, String password, String name){
        this.userId = userId;
        this.password = password;
        this.name = name;
    }
}
