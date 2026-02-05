package com.nhnacademy.room;

import com.nhnacademy.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RoomManager {
    private final Map<Long, ChatRoom> roomsById = new ConcurrentHashMap<>();
    private final Map<String, Long> roomNameToId = new ConcurrentHashMap<>();
    private final IdGenerator idGenerator = new IdGenerator();

    public ChatRoom creatRoom(String roomName){
        if(roomName == null|| roomName.isBlank()){
            throw new IllegalArgumentException("채팅방 이름이 비어있습니다.");
        }
        if(roomNameToId.containsKey(roomName)){
            throw new IllegalArgumentException("이미 존재중인 채팅방이 있습니다.");
        }
        long id = idGenerator.nextId();
        ChatRoom room = new ChatRoom(id, roomName);
        roomsById.put(id, room);
        roomNameToId.put(roomName,id);
        return room;
    }

    public List<ChatRoom> listRooms(){
        return new ArrayList<>(roomsById.values());
    }

    public ChatRoom getRoom(long roomId){
        return roomsById.get(roomId);
    }
}
