package com.nhnacademy.server.handler;

import com.nhnacademy.DTO.ErrorResponse;
import com.nhnacademy.DTO.LogoutSuccessResponse;
import com.nhnacademy.Message;
import com.nhnacademy.server.net.ClientSession;
import com.nhnacademy.server.session.SessionManager;

import java.time.Instant;

public class LogoutHandler {
    private final SessionManager sessionManager;

    public LogoutHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    public void handle(ClientSession client, Message<Object> msg) {
        System.out.println("[LOGOUT] handler called");
        String sessionId = msg.getHeader().getSessionId();
        System.out.println("[LOGOUT] sessionId=" + sessionId);

        if (sessionId == null || sessionManager.getBySessionId(sessionId) == null) {
            client.send(error("AUTH.INVALID_SESSION", "유효하지 않은 세션입니다."));
            return;
        }

        sessionManager.removeBySessionId(sessionId);

        Message.Header header = new Message.Header(
                "LOGOUT-SUCCESS",
                Instant.now().toString(),
                sessionId,
                true
        );
        client.send(new Message<>(header, new LogoutSuccessResponse("로그아웃 되었습니다.")));

        client.close(); // 정책에 따라 끊을지 유지할지 결정
    }

    private Message<ErrorResponse> error(String code, String message) {
        Message.Header h = new Message.Header("ERROR", Instant.now().toString(), null, false);
        return new Message<>(h, new ErrorResponse(code, message));
    }
}
