package com.nhnacademy.DTO.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessageRequest {
    private long roomId;
    private  String message;

    public ChatMessageRequest(){}

    public ChatMessageRequest(long roomId, String message){
        this.roomId = roomId;
        this.message = message;
    }
}
