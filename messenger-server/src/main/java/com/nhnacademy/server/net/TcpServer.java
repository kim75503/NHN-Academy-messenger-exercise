package com.nhnacademy.server.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.AuthRequest;
import com.nhnacademy.DTO.ErrorResponse;
import com.nhnacademy.DTO.LoginRequest;
import com.nhnacademy.Message;
import com.nhnacademy.server.auth.AuthApiClient;
import com.nhnacademy.server.auth.AuthService;
import com.nhnacademy.server.handler.AuthHandler;
import com.nhnacademy.server.handler.LoginHandler;
import com.nhnacademy.server.session.SessionManager;
import com.nhnacademy.server.handler.LogoutHandler;


import java.net.ServerSocket;
import java.net.Socket;
import java.time.Instant;

public class TcpServer {
    private final int port;
    private final ObjectMapper mapper = new ObjectMapper();

    private final AuthApiClient authApiClient;
    private final AuthHandler authHandler;
    private final LogoutHandler logoutHandler;

    private final SessionManager sessionManager = new SessionManager();
    private final AuthService authService = new AuthService();
    private final LoginHandler loginHandler =
            new LoginHandler(sessionManager, authService);


    public TcpServer(int port) {
        this(port, "http://localhost:8080");
    }


    public TcpServer(int port, String authBaseUrl) {
        this.port = port;

        this.authApiClient = new AuthApiClient(authBaseUrl);
        this.authHandler = new AuthHandler(sessionManager, authApiClient);
        this.logoutHandler = new LogoutHandler(sessionManager);
    }

    public void start() throws Exception {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Server started on " + port);

        while (true) {
            Socket socket = serverSocket.accept();
            ClientSession session = new ClientSession(socket);
            new Thread(() -> handleClient(session)).start();
        }
    }

    private void handleClient(ClientSession client) {
        try {
            String json;
            while ((json = client.readFrameJson()) != null) {

                Message<?> base = mapper.readValue(json, Message.class);
                String type = base.getHeader().getType();

                if (!client.isAuthenticated()
                        && !"AUTH".equals(type)
                        && !"LOGIN".equals(type)) {
                    client.send(error(
                            "AUTH.UNAUTHORIZED",
                            "세션이 유효하지 않거나 권한이 없습니다."
                    ));
                    continue;
                }

                switch (type) {
                    case "AUTH" -> {
                        Message<AuthRequest> auth = mapper.readValue(
                                json,
                                mapper.getTypeFactory()
                                        .constructParametricType(Message.class, AuthRequest.class)
                        );
                        authHandler.handle(client, auth);
                    }
                    case "LOGIN" -> {
                        Message<LoginRequest> login = mapper.readValue(
                                json,
                                mapper.getTypeFactory()
                                        .constructParametricType(Message.class, LoginRequest.class)
                        );
                        loginHandler.handle(client, login);
                    }
                    case "LOGOUT" -> {
                        Message<Object> logout = mapper.readValue(
                                json,
                                mapper.getTypeFactory()
                                        .constructParametricType(Message.class, Object.class)
                        );
                        logoutHandler.handle(client, logout);
                    }
                    default -> client.send(error(
                            "REQUEST.UNKNOWN_TYPE",
                            "Unknown type: " + type
                    ));
                }
            }
        } catch (Exception e) {
            client.close();
        }
    }

    private Message<ErrorResponse> error(String code, String message) {
        Message.Header header = new Message.Header(
                "ERROR",
                Instant.now().toString(),
                null,
                false
        );
        return new Message<>(header, new ErrorResponse(code, message));
    }
}
