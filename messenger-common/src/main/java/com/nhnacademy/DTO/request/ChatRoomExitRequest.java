package com.nhnacademy.DTO.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRoomExitRequest {
    private long roomId;

    public ChatRoomExitRequest(){}
    public ChatRoomExitRequest(long roomId){
        this.roomId = roomId;
    }
}
