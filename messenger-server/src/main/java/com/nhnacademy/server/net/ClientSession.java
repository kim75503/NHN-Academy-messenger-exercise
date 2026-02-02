package com.nhnacademy.server.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.net.FrameCodec;


import java.io.*;
import java.net.Socket;

public class ClientSession {
    private final Socket socket;
    private final InputStream in;
    private final OutputStream out;
    private final ObjectMapper mapper = new ObjectMapper();

    private String userId;
    private String sessionId;
    private boolean authenticated;

    public ClientSession(Socket socket) throws IOException {
        this.socket = socket;
        this.in = socket.getInputStream();
        this.out = socket.getOutputStream();
    }

    public String readFrameJson() throws IOException {
        return FrameCodec.readFrame(in); // null이면 연결 종료
    }

    public void send(Object obj) {
        try {
            String json = mapper.writeValueAsString(obj);
            FrameCodec.writeFrame(out, json);
        } catch (IOException e) {
            close();
        }
    }

    public void close() {
        try { socket.close(); } catch (IOException ignored) {}
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public boolean isAuthenticated() { return authenticated; }
    public void setAuthenticated(boolean authenticated) { this.authenticated = authenticated; }
}
