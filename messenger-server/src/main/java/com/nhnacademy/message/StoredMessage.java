package com.nhnacademy.message;

import lombok.Getter;

import java.time.Instant;

@Getter
public class StoredMessage {
    private final long messageId;
    private final long roomId;
    private final String senderId;
    private final String senderName;
    private final Instant timestamp;
    private final String content;

    public StoredMessage(long messageId, long roomId,String senderId, String senderName ,Instant timestamp, String content){
        this.messageId = messageId;
        this.roomId = roomId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.timestamp = timestamp;
        this.content = content;

    }
}
