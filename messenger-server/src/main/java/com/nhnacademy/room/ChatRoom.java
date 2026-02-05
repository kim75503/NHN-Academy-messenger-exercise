package com.nhnacademy.room;

import lombok.Getter;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class ChatRoom {
    private final long roomId;
    private final String roomName;
    private final Set<String> participants = ConcurrentHashMap.newKeySet();

    public ChatRoom(long roomId, String roomName){
        this.roomId = roomId;
        this.roomName = roomName;
    }

    public boolean join(String userId) {return participants.add(userId);}
    public boolean leave(String userId) {return participants.remove(userId);}

    public int userCount(){return participants.size();}

}
