package com.nhnacademy.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.Message;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

@Slf4j
public class ClientConnection implements AutoCloseable {
    private static ClientConnection instance;

    @Getter
    private Socket socket;
    private PrintWriter out;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private ClientConnection() {}

    public static ClientConnection getInstance() {
        if (instance == null) {
            instance = new ClientConnection();
        }
        return instance;
    }

    public void connect(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        // [중요] UTF_8 설정 및 오토플러시(true) 적용
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        log.info("ClientConnection: 서버 연결 성공 ({}:{})", host, port);
    }

    // 문자열의 날것을 보냄
    public void sendRaw(String rawPacket) {
        try {
            if (out != null) {
                // 이미 message-length와 \n이 포함되어 있으므로 print로 그대로 밀어넣음
                out.print(rawPacket);
                out.flush();
                log.debug("[RAW 전송 완료] 데이터가 서버로 직접 발송되었습니다.");
            }
        } catch (Exception e) {
            log.error("RAW 메시지 전송 실패: {}", e.getMessage());
        }
    }
    // 메시지를 받아 json으로 변환 후 다시 전송
    public void send(Message<?> message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

            // 프로토콜 규격에 맞춰 전송
            out.println("message-length: " + bytes.length);
            out.println(json);

            log.debug("객체 전송 확인 - Header: message-length: {}, json: {}", bytes.length, json);
        } catch (Exception e) {
            log.error("객체 메시지 전송 실패: {}", e.getMessage());
        }
    }

    // 일반 채팅
    public void send(String text) {
        try {
            String payload = String.format("{\"header\":null,\"data\":\"%s\"}", text);
            byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);

            // 합쳐서 sendRaw로 전달하거나 직접 전송
            String finalPacket = "message-length: " + bytes.length + "\n" + payload + "\n";
            sendRaw(finalPacket);
        } catch (Exception e) {
            log.error("텍스트 전송 실패: {}", e.getMessage());
        }
    }

    @Override
    public void close(){
        try {
            if (out != null) out.close();
            if (socket != null) socket.close();
            log.info("ClientConnection 연결 종료");
        } catch (IOException e) {
            log.error("닫기 오류: {}", e.getMessage());
        }
    }
}