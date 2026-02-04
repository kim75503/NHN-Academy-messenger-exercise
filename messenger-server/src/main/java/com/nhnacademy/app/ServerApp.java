package com.nhnacademy.app;

import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.auth.UserRepository;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.dispatch.HandlerFactory;
import com.nhnacademy.dispatch.MessageDispatcher;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.net.TcpServer;

public class ServerApp {
    public static void main(String[] args) throws Exception{
        int port = 9000;

        JsonCodec jsonCodec = new JsonCodec(JsonCodec.defaultMapper());
        UserRepository userRepository = new UserRepository();
        SessionManager sessionManager = new SessionManager();

        HandlerFactory factory = new HandlerFactory(userRepository, sessionManager);
        MessageDispatcher dispatcher = new MessageDispatcher(sessionManager, factory);

        TcpServer server = new TcpServer(port);
        server.start(socket -> {
            System.out.println("[서버] 연결됨: " + socket.getRemoteSocketAddress());
            ClientConnection conn = new ClientConnection(socket, jsonCodec, dispatcher);
            new Thread(conn).start();
        });
    }
}
