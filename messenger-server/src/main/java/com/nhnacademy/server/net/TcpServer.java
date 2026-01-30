package com.nhnacademy.server.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.LoginRequest;
import com.nhnacademy.Message;
import com.nhnacademy.server.auth.AuthService;
import com.nhnacademy.server.handler.LoginHandler;
import com.nhnacademy.server.session.SessionManager;
import com.nhnacademy.server.handler.LogoutHandler;

import java.net.ServerSocket;
import java.net.Socket;

public class TcpServer {
    private final int port;
    private final ObjectMapper mapper = new ObjectMapper();

    private final LogoutHandler logoutHandler;
    private final SessionManager sessionManager = new SessionManager();
    private final AuthService authService = new AuthService();
    private final LoginHandler loginHandler =
            new LoginHandler(sessionManager, authService);

    public TcpServer(int port) {
        this.port = port;
        logoutHandler = new LogoutHandler(sessionManager);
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
            String line;
            while ((line = client.readLine()) != null) {
                Message<?> msg = mapper.readValue(line, Message.class);
                String type = msg.getHeader().getType();

                if ("LOGIN".equals(type)) {
                    Message<LoginRequest> login =
                            mapper.readValue(line,
                                    mapper.getTypeFactory()
                                            .constructParametricType(Message.class, LoginRequest.class));

                    loginHandler.handle(client, login);

                } else if ("LOGOUT".equals(type)) {
                    // data는 없어도 되니까 Object로 파싱
                    Message<Object> logout =
                            mapper.readValue(line,
                                    mapper.getTypeFactory()
                                            .constructParametricType(Message.class, Object.class));

                    logoutHandler.handle(client, logout);

                } else {
                    // (선택) 알 수 없는 타입이면 ERROR 응답
                    // client.send(...) 로 ERROR 보내고 continue
                    // 지금은 최소 동작만 원하면 생략 가능
                }
            }
        } catch (Exception e) {
            client.close();
        }
    }
    }