package com.nhnacademy.DTO;

public class RoomEnterData {
    private long roomId;

    public RoomEnterData() {}
    public RoomEnterData(long roomId) { this.roomId = roomId; }

    public long getRoomId() { return roomId; }
    public void setRoomId(long roomId) { this.roomId = roomId; }
}
