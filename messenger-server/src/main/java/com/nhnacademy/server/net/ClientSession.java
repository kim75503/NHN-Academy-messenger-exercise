package com.nhnacademy.server.net;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientSession {
    private final Socket socket;
    private final BufferedReader in;
    private final BufferedWriter out;

    private final ObjectMapper mapper = new ObjectMapper();

    private String userId;
    private String sessionId;

    public ClientSession(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    public String readLine() throws IOException {
        return in.readLine(); // 한 줄 JSON 프로토콜이라고 가정
    }

    public void send(Object messageObj) {
        try {
            String json = mapper.writeValueAsString(messageObj);
            out.write(json);
            out.newLine();
            out.flush();
        } catch (IOException e) {
            // 전송 실패 시 연결 끊긴 것으로 보고 닫기
            close();
        }
    }

    public void close() {
        try { socket.close(); } catch (IOException ignored) {}
    }

    public Socket getSocket() { return socket; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
