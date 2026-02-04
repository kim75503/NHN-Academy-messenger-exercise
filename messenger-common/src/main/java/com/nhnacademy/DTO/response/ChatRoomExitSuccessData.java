package com.nhnacademy.DTO.response;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ChatRoomExitSuccessData {
    private long roomId;
    private String message;

    public ChatRoomExitSuccessData(){}

    public ChatRoomExitSuccessData(long roomId , String message){
        this.roomId = roomId;
        this.message = message;
    }
}
