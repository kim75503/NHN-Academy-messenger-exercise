package com.nhnacademy.dispatch.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.request.ChatRoomEnterRequest;
import com.nhnacademy.DTO.response.ChatRoomEnterSuccessData;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.dispatch.RoomBroadcaster;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.*;
import com.nhnacademy.room.ChatRoom;
import com.nhnacademy.room.RoomManager;

import java.time.Instant;
import java.util.ArrayList;

public class ChatRoomEnterHandler implements  MessageHandler{
    private final RoomManager roomManager;
    private final SessionManager sessionManager;
    private final RoomBroadcaster broadcaster;

    ObjectMapper om = JsonCodec.defaultMapper();
    private final EnvelopeMapper mapper = new EnvelopeMapper(om);

    public ChatRoomEnterHandler(RoomManager roomManager, SessionManager sessionManager, RoomBroadcaster broadcaster){
        this.roomManager = roomManager;
        this.sessionManager = sessionManager;
        this.broadcaster = broadcaster;
    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection)throws Exception{
        ChatRoomEnterRequest data = mapper.toRequestData(request);

        ChatRoom room = roomManager.getRoom(data.getRoomId());
        if(room == null){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.ROOM_NOT_FOUND, "채팅방을 찾을 수 없습니다."));
            return;
        }

        String userId = sessionManager.userIdOf(request.getHeader().getSessionId());
        boolean joined = room.join(userId);
        if (!joined) {
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.ROOM_ALREADY_JOINED, "이미 입장된 방입니다."));
            return;
        }
        broadcaster.pushRoomEnter(room.getRoomId(), userId, room.getParticipants());


        Header header = new Header(MessageType.CHAT_ROOM_ENTER, Instant.now(), null, true);
        connection.send(new Envelope<>(header, new ChatRoomEnterSuccessData(room.getRoomId(), new ArrayList<>(room.getParticipants()))));
    }
}
