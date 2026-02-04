package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ChatMessageHistorySuccessData {
    private long roomId;
    private List<ChatMessageItem> messages;
    private  boolean hasMore;

    public ChatMessageHistorySuccessData(){}

    public ChatMessageHistorySuccessData(long roomId, List<ChatMessageItem> messages, boolean hasMore){
        this.roomId = roomId;
        this.messages = messages;
        this.hasMore = hasMore;
    }
}
