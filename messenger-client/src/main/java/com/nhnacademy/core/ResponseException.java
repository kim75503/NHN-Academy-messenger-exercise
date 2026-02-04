package com.nhnacademy.core;

import com.nhnacademy.protocol.ErrorCode;

public class ResponseException extends  RuntimeException{
    private final ErrorCode code;

    public ResponseException(ErrorCode code, String message){
        super(message);
        this.code = code;
    }

    public ErrorCode getCode() { return code;}
}
