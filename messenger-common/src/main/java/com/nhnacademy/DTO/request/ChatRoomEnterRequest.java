package com.nhnacademy.DTO.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRoomEnterRequest {
    private long roomId;

    public ChatRoomEnterRequest(){}

    public ChatRoomEnterRequest(long roomId){
        this.roomId = roomId;
    }
}
