package com.nhnacademy.net;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class TcpServer {
    private final int port;

    public TcpServer(int  port){
        this.port = port;
    }

    public void start(ConnectionHandler handler) throws IOException{
        try(ServerSocket serverSocket = new ServerSocket(port)){
            System.out.println("[서버] 접속 대기: " + port);

            while(true){
                Socket socket = serverSocket.accept();
                handler.onConnect(socket);
            }
        }
    }

    @FunctionalInterface
    public interface ConnectionHandler{
        void onConnect(Socket socket)throws  IOException;
    }
}
