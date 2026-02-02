package com.nhnacademy.server;

import com.nhnacademy.server.net.TcpServer;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        new TcpServer(9000).start();
    }
}
