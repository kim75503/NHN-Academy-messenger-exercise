package com.nhnacademy.DTO.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    private String userId;
    private String password;

    public LoginRequest(){}

    public LoginRequest(String userId, String password){
        this.userId = userId;
        this.password = password;
    }

}
