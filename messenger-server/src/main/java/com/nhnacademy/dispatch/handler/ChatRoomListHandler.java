package com.nhnacademy.dispatch.handler;

import com.nhnacademy.DTO.response.ChatRoomListSuccessData;
import com.nhnacademy.DTO.response.RoomInfo;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;
import com.nhnacademy.room.RoomManager;

import java.time.Instant;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class ChatRoomListHandler implements  MessageHandler{
    private final RoomManager roomManager;

    public ChatRoomListHandler(RoomManager roomManager){
        this.roomManager = roomManager;
    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection) throws Exception{
        var rooms = roomManager.listRooms().stream()
                .map(r -> new RoomInfo(r.getRoomId(), r.getRoomName(), r.userCount(), new ArrayList<>(r.getParticipants())))
                .collect(Collectors.toList());
        Header header = new Header(MessageType.CHAT_ROOM_LIST, Instant.now(), null , true);
        connection.send(new Envelope<>(header, new ChatRoomListSuccessData(rooms)));
    }
}
