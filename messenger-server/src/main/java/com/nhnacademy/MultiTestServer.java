package com.nhnacademy;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
public class MultiTestServer {
    private static final List<PrintWriter> clientWriters = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            System.out.println("멀티용 서버 테스트 가동 중");

            while (!Thread.currentThread().isInterrupted()) { // 무한루프 종료 조건 명시
                Socket newClientSocket = serverSocket.accept();
                System.out.println("새 클라이언트 연결 성공: " + newClientSocket.getInetAddress());

                new Thread(() -> handleClient(newClientSocket)).start();
            }
        } catch (IOException e) {
            log.error("서버 가동 중 오류 발생: {}", e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        // 3. 자원 해제를 보장하는 try-with-resources 구조 유지
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            clientWriters.add(out);

            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("받은 데이터: " + line);

                synchronized (clientWriters) {
                    for (PrintWriter writer : clientWriters) {
                        writer.println("서버 응답: " + line);
                    }
                }
            }
        } catch (IOException e) {
            log.info("클라이언트 통신 오류: {}", e.getMessage());
        } finally {
            log.info("연결 종료");
        }
    }
}