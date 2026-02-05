package com.nhnacademy.dispatch.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.request.ChatRoomCreateRequest;
import com.nhnacademy.DTO.response.ChatRoomCreateSuccessData;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.*;
import com.nhnacademy.room.ChatRoom;
import com.nhnacademy.room.RoomManager;

import java.time.Instant;

public class ChatRoomCreateHandler implements  MessageHandler{
    private final RoomManager roomManager;

    ObjectMapper om = JsonCodec.defaultMapper();
    private final EnvelopeMapper mapper = new EnvelopeMapper(om);

    public ChatRoomCreateHandler(RoomManager roomManager){
        this.roomManager = roomManager;
    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection)throws Exception{
        ChatRoomCreateRequest data = mapper.toRequestData(request);

        try{
            ChatRoom room = roomManager.creatRoom(data.getRoomName());

            Header header = new Header(MessageType.CHAT_ROOM_CREATE, Instant.now(), null, true);
            connection.send(new Envelope<>(header, new ChatRoomCreateSuccessData(room.getRoomId(), room.getRoomName())));
        }catch (IllegalArgumentException e){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.ROOM_ALREADY_EXISTS, "이미 존재하는 채팅방입니다."));
        }
    }
}
