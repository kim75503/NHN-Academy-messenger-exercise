package com.nhnacademy.dispatch.handler;

import com.nhnacademy.DTO.response.LogoutSuccessData;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;


public class LogoutHandler implements MessageHandler{
    private final SessionManager sessionManager;

    public LogoutHandler(SessionManager sessionManager){
        this.sessionManager = sessionManager;
    }

    @Override
    public void handle(Envelope<?> request, ClientConnection connection) throws Exception{
        String sessionId = request.getHeader().getSessionId();
        sessionManager.invalidate(sessionId);

        Header header = new Header(MessageType.LOGOUT, Instant.now(), null, true);
        connection.send(new Envelope<>(header, new LogoutSuccessData("로그아웃 되었습니다.")));
    }
}
