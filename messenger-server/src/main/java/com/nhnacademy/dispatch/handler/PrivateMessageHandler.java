package com.nhnacademy.dispatch.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.request.PrivateMessageRequest;
import com.nhnacademy.DTO.response.PrivateMessagePushData;
import com.nhnacademy.DTO.response.PrivateMessageSuccessData;
import com.nhnacademy.auth.ConnectionRegistry;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.auth.UserRepository;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.*;
import com.nhnacademy.util.IdGenerator;

import java.time.Instant;

public class PrivateMessageHandler implements MessageHandler{

    private final SessionManager sessionManager;
    private final UserRepository userRepository;
    private final ConnectionRegistry registry;
    private final IdGenerator messageIdGenerator;

    ObjectMapper om = JsonCodec.defaultMapper();
    private final EnvelopeMapper mapper = new EnvelopeMapper(om);

    public PrivateMessageHandler(SessionManager sessionManager,
                                 UserRepository userRepository,
                                 ConnectionRegistry registry,
                                 IdGenerator messageIdGenerator){
        this.sessionManager = sessionManager;
        this.userRepository = userRepository;
        this.registry = registry;
        this.messageIdGenerator = messageIdGenerator;
    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection) throws Exception{
        PrivateMessageRequest data = mapper.toRequestData(request);

        String senderId = sessionManager.userIdOf(request.getHeader().getSessionId());
        if(senderId == null){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.AUTH_INVALID_SESSION, "유효하지 않은 세션입니다."));
            return;
        }

        if(data.getReceiverId() == null || userRepository.findById(data.getReceiverId()).isEmpty()){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.USER_NOT_FOUND, "수신자를 찾을 수 없습니다."));
            return;
        }
        long messageId =messageIdGenerator.nextId();

        Header ackHeader = new Header(MessageType.PRIVATE_MESSAGE, Instant.now(), null, true);
        connection.send(new Envelope<>(ackHeader,
                new PrivateMessageSuccessData(senderId, data.getReceiverId(), "귓속말이 전송되었습니다.", messageId)));

        ClientConnection target = registry.get(data.getReceiverId());
        if(target != null){
            Header pushHeader = new Header(MessageType.PUSH_PRIVATE_MESSAGE, Instant.now(), null, true);
            target.send(new Envelope<>(pushHeader,
                    new PrivateMessagePushData(messageId, senderId, data.getReceiverId(), data.getMessage(), Instant.now())));
        }
    }

}
