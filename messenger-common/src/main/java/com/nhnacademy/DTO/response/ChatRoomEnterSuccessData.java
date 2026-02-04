package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class ChatRoomEnterSuccessData {
    private long roomId;
    private List<String> users;

    public ChatRoomEnterSuccessData(){}

    public ChatRoomEnterSuccessData(long roomId, List<String> users){
        this.roomId = roomId;
        this.users = users;
    }
}
