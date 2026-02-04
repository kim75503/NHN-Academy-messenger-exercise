package com.nhnacademy.protocol;

import lombok.Getter;

@Getter
public class ErrorData {
    private ErrorCode code;
    private String message;

    public ErrorData(){}

    public ErrorData(ErrorCode code, String message){
        this.code = code;
        this.message = message;
    }

    public void setCode(ErrorCode code){this.code = code;}
    public void setMessage(String message){this.message = message;}
}
