package com.nhnacademy.DTO.response;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ChatMessageSuccessData {
    private long roomId;
    private long messageId;

    public ChatMessageSuccessData(){}
    public ChatMessageSuccessData(long roomId, long messageId){
        this.roomId = roomId;
        this.messageId = messageId;
    }
}
