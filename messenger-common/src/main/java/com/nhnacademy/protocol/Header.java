package com.nhnacademy.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class Header {
    private MessageType type;
    private Instant timestamp;
    private String sessionId;
    private Boolean success;

    public Header(){}

    public Header(MessageType type){
        this.type = type;
        this.success = null;
        this.sessionId = null;
        this.timestamp = null;
    }

    public Header(MessageType type, String sessionId){
        this.type = type;
        this.sessionId = sessionId;
        this.timestamp = null;
        this.success = null;

    }

    public Header(MessageType type, Instant timestamp, String sessionId, Boolean success){
        this.type = type;
        this.timestamp = timestamp;
        this.sessionId = sessionId;
        this.success =success;
    }
}
