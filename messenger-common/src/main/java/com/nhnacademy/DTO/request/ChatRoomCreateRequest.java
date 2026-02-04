package com.nhnacademy.DTO.request;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRoomCreateRequest {
    private String roomName;

    public ChatRoomCreateRequest(){}
    public ChatRoomCreateRequest(String roomName){
        this.roomName = roomName;
    }
}
