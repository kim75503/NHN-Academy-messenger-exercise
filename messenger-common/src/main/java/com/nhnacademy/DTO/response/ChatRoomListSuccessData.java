package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class ChatRoomListSuccessData {
    private List<RoomInfo> rooms;

    public ChatRoomListSuccessData(){}

    public ChatRoomListSuccessData(List<RoomInfo> rooms){
        this.rooms = rooms;
    }

}
