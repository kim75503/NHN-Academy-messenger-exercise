package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class ChatMessageBroadcastData {
    private long roomId;
    private long messageId;
    private String senderId;
    private String content;
    private Instant timestamp;

    public ChatMessageBroadcastData(){}

    public ChatMessageBroadcastData(long roomId, long messageId, String senderId, String content, Instant timestamp){
        this.roomId = roomId;
        this.messageId = messageId;
        this.senderId = senderId;
        this.content = content;
        this.timestamp =timestamp;
    }
}
