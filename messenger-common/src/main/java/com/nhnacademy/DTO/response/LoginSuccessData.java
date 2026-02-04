package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginSuccessData {
    private String userId;
    private String sessionId;
    private String message;

    public LoginSuccessData(){}

    public LoginSuccessData(String userId, String sessionId, String message){
        this.userId = userId;
        this.sessionId = sessionId;
        this.message = message;
    }

}
