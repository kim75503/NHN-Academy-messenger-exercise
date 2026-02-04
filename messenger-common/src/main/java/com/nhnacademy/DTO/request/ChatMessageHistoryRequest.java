package com.nhnacademy.DTO.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessageHistoryRequest {
    private long roomId;
    private int limit;
    private Long beforeMessageId;

    public ChatMessageHistoryRequest(){}

    public ChatMessageHistoryRequest(long roomId, int limit, Long beforeMessageId){
        this.roomId = roomId;
        this.limit = limit;
        this.beforeMessageId = beforeMessageId;
    }
}
