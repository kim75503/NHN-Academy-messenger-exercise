package com.nhnacademy.dispatch.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.request.ChatRoomExitRequest;
import com.nhnacademy.DTO.response.ChatRoomExitSuccessData;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.dispatch.RoomBroadcaster;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.*;
import com.nhnacademy.room.ChatRoom;
import com.nhnacademy.room.RoomManager;

import java.time.Instant;
import java.util.logging.ErrorManager;

public class ChatRoomExitHandler implements MessageHandler{
    private final RoomManager roomManager;
    private final SessionManager sessionManager;
    private final RoomBroadcaster broadcaster;

    ObjectMapper om = JsonCodec.defaultMapper();
    private final EnvelopeMapper mapper = new EnvelopeMapper(om);

    public ChatRoomExitHandler(RoomManager roomManager, SessionManager sessionManager, RoomBroadcaster broadcaster){
        this.roomManager = roomManager;
        this.sessionManager = sessionManager;
        this.broadcaster = broadcaster;
    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection) throws Exception {
        ChatRoomExitRequest data = mapper.toRequestData(request);

        ChatRoom room = roomManager.getRoom(data.getRoomId());
        if(room == null ){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.ROOM_NOT_FOUND, "채팅방을 찾을 수 없습니다."));
            return;
        }

        String userId = sessionManager.userIdOf(request.getHeader().getSessionId());

        boolean leaved = room.leave(userId);
        if (!leaved) {
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.ROOM_ALREADY_EXITED, "입장되어 있지 않은 방입니다"));
            return;
        }
        broadcaster.pushRoomExit(room.getRoomId(), userId, room.getParticipants());

        Header header = new Header(MessageType.CHAT_ROOM_EXIT, Instant.now(), null, true);
        connection.send(new Envelope<>(header, new ChatRoomExitSuccessData(room.getRoomId(), "채팅방에서 나갔습니다.")));
    }
}
