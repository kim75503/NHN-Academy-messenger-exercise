package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomInfo {
    private long roomId;
    private String roomName;
    private int userCount;

    public RoomInfo(){}

    public RoomInfo(long roomId, String roomName, int userCount){
        this.roomId = roomId;
        this.roomName = roomName;
        this.userCount = userCount;
    }
}
