package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;


@Getter
@Setter
public class ChatMessageItem {
    private long messageId;
    private String senderId;
    private String senderName;
    private Instant timestamp;
    private String content;

    public ChatMessageItem(){}

    public ChatMessageItem(long messageId, String senderId, String senderName, Instant timestamp, String content){
        this.messageId = messageId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.timestamp = timestamp;
        this.content = content;
    }
}
