package com.nhnacademy.DTO.response;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ChatRoomCreateSuccessData {
    private long roomId;
    private String roomName;

    public ChatRoomCreateSuccessData() {}

    public ChatRoomCreateSuccessData(long roomId, String roomName) {
        this.roomId = roomId;
        this.roomName = roomName;
    }

}
