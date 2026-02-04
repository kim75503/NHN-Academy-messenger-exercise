package com.nhnacademy.DTO.response;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LogoutSuccessData {
    private String message;

    public LogoutSuccessData(){}
    public LogoutSuccessData(String message){
        this.message = message;
    }

}
