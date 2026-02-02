package com.nhnacademy;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

// 간단한 테스트용 서버 -> 싱글용
public class SimpleTestServer {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(12345);
        System.out.println("테스트 서버 가동 중... 클라이언트를 기다립니다.");

        try (Socket client = serverSocket.accept();
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {

            System.out.println("클라이언트 연결됨!");
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("클라이언트가 보낸 메시지: " + line);
                out.println("서버 응답: " + line); // 받은 메시지를 그대로 돌려줌 (Echo)
            }
        }
    }
}
