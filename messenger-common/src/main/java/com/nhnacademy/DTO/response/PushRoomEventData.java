package com.nhnacademy.DTO.response;

import lombok.Getter;

@Getter
public class PushRoomEventData {
    private long roomId;
    private String userId;
    private int userCount;

    public PushRoomEventData() {}

    public PushRoomEventData(long roomId, String userId, int userCount) {
        this.roomId = roomId;
        this.userId = userId;
        this.userCount = userCount;
    }
}
