package com.nhnacademy.runable;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.event.action.impl.SendMessageAction;
import com.nhnacademy.event.observer.impl.MessageSendObserver;
import com.nhnacademy.event.subject.EventType;
import com.nhnacademy.event.subject.Subject;
import com.nhnacademy.event.subject.MessageSubject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MessageClient implements Runnable{
    private final Socket clientSocket;
    //serverAddress, serverPort -> 필드 생성자로 변환
    @Getter // public interface subject -> return this.subject
    private final Subject subject;
    // Json 변환
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MessageClient(String serverAddress, int serverPort) {
        this.subject = new MessageSubject();

        try {
            this.clientSocket = new Socket(serverAddress, serverPort);
            log.info("서버 연결 성공: {}:{}", serverAddress, serverPort);
            startReceivedMessageClient();
        } catch (IOException e) {
            log.error("연결 실패");
            throw new RuntimeException("연결 실패", e);
        }
    }
    private void startReceivedMessageClient() {
        // ReceivedMessageClient 생성자도 InputStream과 Subject를 받도록 맞춰야 합니다
        try {
            ReceivedMessageClient receivedMessageClient = new ReceivedMessageClient(clientSocket.getInputStream(), subject);
            new Thread(receivedMessageClient).start();
        } catch (IOException e) {
            log.error("수신 스트림 실패");
        }
    }
    @Override
    public void run() {
        try(PrintWriter out = new PrintWriter(clientSocket.getOutputStream(),true)) {
            configSendObserver(out);
            // 2. UI 기동 (콘솔 모드 혹은 JavaFX 선택)
            // 사용자님이 말씀하신 "있어보이는" GUI는 나중에 여기서 교체!
            log.info("메시지 클라이언트 시스템 가동...");

            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            log.error("통신 엔진 오류: {}", e.getMessage());
        } finally {
            closeSocket();
        }
    }
    private void configSendObserver(PrintWriter out) {
        // 여기서 SendMessageAction이 이제 String이 아닌 Message<?> 객체를 받아서
        // objectMapper.writeValueAsString()으로 변환 후 out.println() 하도록 고쳐야 합니다.
        SendMessageAction action = new SendMessageAction(out, objectMapper);
        subject.register(EventType.SEND, new MessageSendObserver(action));
    }

    private void closeSocket() {
        if (Objects.nonNull(clientSocket)) {
            try { clientSocket.close(); } catch (IOException ignored) {}
        }
    }
}
