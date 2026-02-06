package com.nhnacademy.dispatch.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.request.LoginRequest;
import com.nhnacademy.DTO.response.LoginSuccessData;
import com.nhnacademy.auth.ConnectionRegistry;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.auth.UserRecord;
import com.nhnacademy.auth.UserRepository;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.*;

import java.time.Instant;
import java.util.logging.Handler;

public class LoginHandler implements MessageHandler{
    private final UserRepository userRepository;
    private final SessionManager sessionManager;
    private final ConnectionRegistry registry;

    ObjectMapper om = JsonCodec.defaultMapper();
    private final EnvelopeMapper mapper = new EnvelopeMapper(om);

    public LoginHandler(UserRepository userRepository, SessionManager sessionManager,ConnectionRegistry registry){
        this.userRepository = userRepository;
        this.sessionManager = sessionManager;
        this.registry = registry;
    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection)throws  Exception{

        LoginRequest data = mapper.toRequestData(request);

        if(data == null || data.getUserId() == null || data.getPassword() == null){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.AUTH_INVALID_CREDENTIALS, "잘못된 사용자 이름 또는 비밀번호"));
            return;
        }

        UserRecord user = userRepository.findById(data.getUserId()).orElse(null);
        if(user == null || !user.getPassword().equals(data.getPassword())){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.AUTH_INVALID_CREDENTIALS, "잘못된 사용자 이름 또는 비밀번호"));;
            return;
        }

        String sessionId = sessionManager.createSession(user.getUserId());

        Header header = new Header(MessageType.LOGIN, Instant.now(), null, true);
        LoginSuccessData respData = new LoginSuccessData(user.getUserId(), sessionId, "환영합니다!");
        user.setOnline(true); registry.register(user.getUserId(), connection);
        connection.send(new Envelope<>(header, respData));
    }
}
