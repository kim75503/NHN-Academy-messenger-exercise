package com.nhnacademy.dispatch.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.request.ChatMessageHistoryRequest;
import com.nhnacademy.DTO.response.ChatMessageHistorySuccessData;
import com.nhnacademy.DTO.response.ChatMessageItem;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.message.MessageStore;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.*;
import com.nhnacademy.room.ChatRoom;
import com.nhnacademy.room.RoomManager;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ChatMessageHistoryHandler implements MessageHandler{

    private final RoomManager roomManager;
    private final MessageStore messageStore;
    private final SessionManager sessionManager;

    ObjectMapper om = JsonCodec.defaultMapper();
    private final EnvelopeMapper mapper = new EnvelopeMapper(om);


    public ChatMessageHistoryHandler(RoomManager roomManager, MessageStore messageStore, SessionManager sessionManager){
        this.roomManager =roomManager;
        this.messageStore = messageStore;
        this.sessionManager = sessionManager;
    }
    @Override
    public void handle(Envelope<?> request, ClientConnection connection) throws Exception{
        ChatMessageHistoryRequest data = mapper.toRequestData(request);

        ChatRoom room = roomManager.getRoom(data.getRoomId());
        if(room == null){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.ROOM_NOT_FOUND, "채팅방을 찾을 수 없습니다."));
            return;
        }
        String sessionId = request.getHeader() != null ? request.getHeader().getSessionId() : null;
        String userId = (sessionId != null) ? sessionManager.userIdOf(sessionId) : null;
        if (userId == null) {
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.AUTH_INVALID_SESSION, "유효하지 않은 세션입니다."));
            return;
        }
        if(!room.getParticipants().contains(userId)){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.AUTH_UNAUTHORIZED, "해당 채팅방에 입장한 사용자만 메시지를 보낼 수 있습니다."));
            return;
        }

        int limit = data.getLimit();
        if(limit <= 0 || limit > 200) limit = 50;

        var result = messageStore.query(data.getRoomId(), limit, data.getBeforeMessageId());

        List<ChatMessageItem> items = result.messages().stream()
                .map(m -> new ChatMessageItem(
                        m.getMessageId(),
                        m.getSenderId(),
                        m.getSenderName(),
                        m.getTimestamp(),
                        m.getContent()
                )).collect(Collectors.toList());

        Collections.reverse(items);

        Header header = new Header(MessageType.CHAT_MESSAGE_HISTORY, Instant.now(), null, true);
        connection.send(new Envelope<>(header,
                new ChatMessageHistorySuccessData(data.getRoomId(),items, result.hasMore())));
    }
}
