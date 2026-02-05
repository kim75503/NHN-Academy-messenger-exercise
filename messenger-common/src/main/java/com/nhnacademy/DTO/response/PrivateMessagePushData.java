package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class PrivateMessagePushData {
    private long messageId;
    private String senderId;
    private String receiverId;
    private String content;
    private Instant timestamp;

    public PrivateMessagePushData() {}

    public PrivateMessagePushData(long messageId, String senderId, String receiverId, String content, Instant timestamp){
        this.messageId  = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = timestamp;
    }

}
