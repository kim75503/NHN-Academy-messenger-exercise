package com.nhnacademy.dispatch.handler;

import com.nhnacademy.DTO.response.LogoutSuccessData;
import com.nhnacademy.auth.ConnectionRegistry;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.auth.UserRepository;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;


public class LogoutHandler implements MessageHandler{
    private final SessionManager sessionManager;
    private final UserRepository userRepository;
    private final ConnectionRegistry registry;
    public LogoutHandler(UserRepository userRepository, SessionManager sessionManager, ConnectionRegistry registry){
        this.userRepository = userRepository;
        this.sessionManager = sessionManager;
        this.registry = registry;

    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection) throws Exception{
        String sessionId = request.getHeader().getSessionId();
        String userId = sessionManager.userIdOf(sessionId);

        if (userId != null) {
            userRepository.findById(userId).ifPresent(u -> u.setOnline(false));
            registry.unregister(userId);
        }
        sessionManager.invalidate(sessionId);

        Header header = new Header(MessageType.LOGOUT, Instant.now(), null, true);
        connection.send(new Envelope<>(header, new LogoutSuccessData("로그아웃 되었습니다.")));
    }
}
