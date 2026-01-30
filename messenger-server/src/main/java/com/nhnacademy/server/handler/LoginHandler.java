package com.nhnacademy.server.handler;

import com.nhnacademy.DTO.ErrorResponse;
import com.nhnacademy.DTO.LoginRequest;
import com.nhnacademy.DTO.LoginSuccessResponse;
import com.nhnacademy.Message;
import com.nhnacademy.server.auth.AuthService;
import com.nhnacademy.server.net.ClientSession;
import com.nhnacademy.server.session.SessionManager;

import java.time.Instant;
import java.util.UUID;

public class LoginHandler {
    private final SessionManager sessionManager;
    private final AuthService authService;

    public LoginHandler(SessionManager sessionManager, AuthService authService) {
        this.sessionManager = sessionManager;
        this.authService = authService;
    }

    public void handle(ClientSession client, Message<LoginRequest> msg) {
        String userId = msg.getData().getUserId();
        String pw = msg.getData().getPassword();

        // 1) 자격 검증
        if (!authService.validate(userId, pw)) {
            client.send(error("AUTH.INVALID_CREDENTIALS", "Invalid username or password"));
            return;
        }

        // 2) 중복 로그인 방지(필요하면)
        if (sessionManager.isUserOnline(userId)) {
            client.send(error("AUTH.DUPLICATE_LOGIN", "User already logged in"));
            return;
        }

        // 3) 세션 발급
        String sessionId = UUID.randomUUID().toString();
        client.setUserId(userId);
        client.setSessionId(sessionId);
        sessionManager.put(sessionId, userId, client);

        // 4) 성공 응답
        Message.Header header = new Message.Header(
                "LOGIN-SUCCESS",
                Instant.now().toString(),
                sessionId,
                true
        );
        LoginSuccessResponse data = new LoginSuccessResponse(userId, sessionId, "Welcome!");
        client.send(new Message<>(header, data));
    }

    private Message<ErrorResponse> error(String code, String message) {
        Message.Header h = new Message.Header("ERROR", Instant.now().toString(), null, false);
        return new Message<>(h, new ErrorResponse(code, message));
    }
}
