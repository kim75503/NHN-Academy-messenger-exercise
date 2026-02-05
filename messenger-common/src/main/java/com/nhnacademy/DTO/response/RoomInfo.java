package com.nhnacademy.DTO.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RoomInfo {
    private long roomId;
    private String roomName;
    private int userCount;
    private List<String> participants;

    public RoomInfo(){}

    public RoomInfo(long roomId, String roomName, int userCount, List<String> participants){
        this.roomId = roomId;
        this.roomName = roomName;
        this.userCount = userCount;
        this.participants = participants;
    }
}
