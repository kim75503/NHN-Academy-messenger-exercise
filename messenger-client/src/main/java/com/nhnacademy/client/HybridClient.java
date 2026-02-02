package com.nhnacademy.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.Message;
import com.nhnacademy.DTO.AuthRequest;
import com.nhnacademy.DTO.LoginRequest;
import com.nhnacademy.DTO.LoginResponse;
import com.nhnacademy.net.FrameCodec;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class HybridClient {

    private final ObjectMapper mapper = new ObjectMapper();

    // === 설정 ===
    private final String authBaseUrl;  // e.g. http://localhost:8080
    private final String tcpHost;      // localhost
    private final int tcpPort;         // 9000

    // === 상태 ===
    private Socket socket;
    private BufferedWriter out;
    private BufferedReader in;

    private String apiToken;      // auth-server에서 받은 sessionId (토큰)
    private String tcpSessionId;  // TCP 서버가 AUTH-SUCCESS로 준 sessionId
    private String userId;

    public HybridClient(String authBaseUrl, String tcpHost, int tcpPort) {
        this.authBaseUrl = authBaseUrl;
        this.tcpHost = tcpHost;
        this.tcpPort = tcpPort;
    }

    /**
     * ✅ “사용자 입장”에서 로그인 1번 호출하면 끝.
     * - HTTP 로그인
     * - TCP 연결
     * - TCP AUTH
     */
    public void loginAllInOne(String userId, String password) throws Exception {
        // 1) HTTP 로그인 → 토큰 발급
        LoginApi loginApi = new LoginApi(authBaseUrl);
        LoginResponse loginRes = loginApi.login(new LoginRequest(userId, password));
        this.apiToken = loginRes.getSessionId();
        this.userId = userId;

        // 2) TCP 연결
        connectTcp();

        // 3) TCP AUTH 보내기
        sendAuth(this.apiToken);

        // 4) AUTH-SUCCESS 응답 대기
        waitForAuthSuccess();
    }

    private void connectTcp() throws IOException {
        socket = new Socket(tcpHost, tcpPort);
        out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    }

    private void sendAuth(String token) throws IOException {
        Message.Header header = new Message.Header(
                "AUTH",
                Instant.now().toString(),
                null,
                true
        );

        Message<AuthRequest> req = new Message<>(header, new AuthRequest(token));
        sendJson(req);
    }

    private void waitForAuthSuccess() throws Exception {
        String json = FrameCodec.readFrame(socket.getInputStream());
        if (json == null) throw new RuntimeException("TCP closed");

        Message<?> base = mapper.readValue(json, Message.class);
        String type = base.getHeader().getType();

        if ("AUTH-SUCCESS".equals(type)) {
            this.tcpSessionId = base.getHeader().getSessionId();
            return;
        }
        if ("ERROR".equals(type)) {
            throw new RuntimeException("AUTH failed: " + json);
        }
        throw new RuntimeException("Unexpected response: " + json);
    }


    private void sendJson(Object obj) throws IOException {
        String json = mapper.writeValueAsString(obj);
        FrameCodec.writeFrame(socket.getOutputStream(), json);
    }

    // 필요하면 로그아웃/요청 보내기 등 확장 가능
    public String getApiToken() { return apiToken; }
    public String getTcpSessionId() { return tcpSessionId; }
    public String getUserId() { return userId; }

    public void close() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }
}
