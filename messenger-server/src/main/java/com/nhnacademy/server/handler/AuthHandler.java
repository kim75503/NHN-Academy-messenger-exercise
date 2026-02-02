package com.nhnacademy.server.handler;

import com.nhnacademy.DTO.AuthRequest;
import com.nhnacademy.DTO.AuthSuccessResponse;
import com.nhnacademy.DTO.ErrorResponse;
import com.nhnacademy.Message;
import com.nhnacademy.server.auth.AuthApiClient;
import com.nhnacademy.server.net.ClientSession;
import com.nhnacademy.server.session.SessionManager;

import java.time.Instant;
import java.util.UUID;

public class AuthHandler {
    private final SessionManager sessionManager;
    private final AuthApiClient authApiClient;

    public AuthHandler(SessionManager sessionManager, AuthApiClient authApiClient) {
        this.sessionManager = sessionManager;
        this.authApiClient = authApiClient;
    }

    public void handle(ClientSession client, Message<AuthRequest> msg) {
        String apiSessionId = msg.getData().getSessionId();

        if (apiSessionId == null || apiSessionId.isBlank()) {
            client.send(error("AUTH.UNAUTHORIZED", "Missing sessionId"));
            return;
        }

        // ✅ API 서버에 진짜 세션인지 검증
        String userId = authApiClient.verifySessionAndGetUserId(apiSessionId);
        if (userId == null || userId.isBlank()) {
            client.send(error("AUTH.UNAUTHORIZED", "Invalid session"));
            return;
        }

        // ✅ TCP 서버에서 사용할 세션 발급(원하면 apiSessionId 그대로 써도 됨)
        String tcpSessionId = UUID.randomUUID().toString();

        client.setUserId(userId);
        client.setSessionId(tcpSessionId);
        client.setAuthenticated(true);  // 아래 4) 참고

        sessionManager.put(tcpSessionId, userId, client);

        Message.Header header = new Message.Header(
                "AUTH-SUCCESS",
                Instant.now().toString(),
                tcpSessionId,
                true
        );

        client.send(new Message<>(header, new AuthSuccessResponse(userId, "OK")));
    }

    private Message<ErrorResponse> error(String code, String message) {
        Message.Header h = new Message.Header("ERROR", Instant.now().toString(), null, false);
        return new Message<>(h, new ErrorResponse(code, message));
    }
}
