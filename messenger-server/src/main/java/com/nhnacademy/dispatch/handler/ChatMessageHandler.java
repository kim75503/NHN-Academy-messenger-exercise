package com.nhnacademy.dispatch.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.request.ChatMessageRequest;
import com.nhnacademy.DTO.response.ChatMessageBroadcastData;
import com.nhnacademy.DTO.response.ChatMessageSuccessData;
import com.nhnacademy.auth.ConnectionRegistry;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.auth.UserRepository;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.message.MessageStore;
import com.nhnacademy.message.StoredMessage;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.*;
import com.nhnacademy.room.ChatRoom;
import com.nhnacademy.room.RoomManager;
import com.nhnacademy.util.IdGenerator;

import java.time.Instant;

public class ChatMessageHandler implements MessageHandler{
    private final RoomManager roomManager;
    private final SessionManager sessionManager;
    private final ConnectionRegistry registry;
    private final IdGenerator messageIdGenerator;
    private final MessageStore messageStore;
    private final UserRepository userRepository;

    ObjectMapper om = JsonCodec.defaultMapper();
    private final EnvelopeMapper mapper = new EnvelopeMapper(om);

    public ChatMessageHandler(RoomManager roomManager, SessionManager sessionManager, ConnectionRegistry registry,
                              IdGenerator messageIdGenerator, MessageStore messageStore, UserRepository userRepository){
        this.roomManager = roomManager;
        this.sessionManager = sessionManager;
        this.registry = registry;
        this.messageIdGenerator = messageIdGenerator;
        this.messageStore = messageStore;
        this.userRepository =userRepository;
    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection) throws Exception{
        ChatMessageRequest data =mapper.toRequestData(request);

        ChatRoom room = roomManager.getRoom(data.getRoomId());
        if(room == null){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.ROOM_NOT_FOUND, "해당 채팅방을 찾을 수 없습니다."));
            return;
        }

        String senderId = sessionManager.userIdOf(request.getHeader().getSessionId());
        if (senderId == null) {
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.AUTH_INVALID_SESSION, "유효하지 않은 세션입니다."));
            return;
        }

        if(!room.getParticipants().contains(senderId)){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.AUTH_UNAUTHORIZED, "해당 채팅방에 입장한 사용자만 메시지를 보낼 수 있습니다."));
            return;
        }

        long messageId = messageIdGenerator.nextId();

        String senderName = userRepository.findById(senderId)
                .map(u -> u.getName())
                .orElse(senderId);

        messageStore.append(new StoredMessage(messageId, data.getRoomId(), senderId, senderName, Instant.now(), data.getMessage()));

        Header ackHeader = new Header(MessageType.CHAT_MESSAGE, Instant.now(), null,true);
        connection.send(new Envelope<>(ackHeader, new ChatMessageSuccessData(data.getRoomId(),messageId)));

        Header pushHeader = new Header(MessageType.PUSH_NEW_MESSAGE, Instant.now(), null, true);
        Envelope<ChatMessageBroadcastData> push = new Envelope<>(
                pushHeader,
                new ChatMessageBroadcastData(data.getRoomId(), messageId, senderId, data.getMessage(), Instant.now())
        );


        for(String userId : room.getParticipants()){
            ClientConnection target = registry.get(userId);
            if(target != null){
                target.send(push);
            }
        }
    }
}
