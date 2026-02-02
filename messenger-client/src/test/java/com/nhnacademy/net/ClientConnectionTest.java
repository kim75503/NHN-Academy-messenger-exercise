package com.nhnacademy.net;

import com.nhnacademy.Message;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

class ClientConnectionTest {
    @Test
    @DisplayName("메시지 전송 규격 검증")
    void testSendProtocol() throws IOException {
        // 빈 포트 자동 할당
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            int port = serverSocket.getLocalPort();

            ClientConnection clientConnection = ClientConnection.getInstance();
            // 싱글톤 패턴 적용
            clientConnection.connect("localhost", port);

            Message<String> message = new Message<>("Hello world");
            clientConnection.send(message);

            // 데이터 검증
            try (Socket serverTest = serverSocket.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(serverTest.getInputStream()))) {

                String header = in.readLine();
                String jsonLength = in.readLine();

                assertFalse(header.startsWith("메시지-길이: "));
                assertNotNull(jsonLength);
            }
        }
    }
}