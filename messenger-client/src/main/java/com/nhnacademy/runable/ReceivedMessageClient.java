package com.nhnacademy.runable;

import com.nhnacademy.Message;
import com.nhnacademy.MessageJson;
import com.nhnacademy.event.subject.EventType;
import com.nhnacademy.event.subject.Subject;
import com.nhnacademy.session.SessionManager;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

@Slf4j
public class ReceivedMessageClient implements Runnable {
    private final BufferedReader reader;
    private final Subject subject;

    public ReceivedMessageClient(InputStream inputStream, Subject subject) {
        this.reader = new BufferedReader(new InputStreamReader(inputStream));
        this.subject = subject;
    }

    @Override
    public void run() {
        log.info("ReceivedMessageClient 실행");
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String json = reader.readLine();
                if (json == null) {
                    log.info("서버와 연결이 끊겼습니다.");
                    break;
                }
                log.debug("받은 메시지: {}", json);

                // 1. JSON 세션 저장 로직
                try {
                    Message<?> message = MessageJson.parse(json);

                    // 서버가 LOGIN_RESPONSE를 줄 때 처리
                    if ("LOGIN_RESPONSE".equals(message.getHeader().getType())) {
                        String sessionId = message.getHeader().getSessionId();
                        if (sessionId != null) {
                            SessionManager.getInstance().setSessionId(sessionId);
                            log.info("로그인 성공! 세션 ID 저장 완료: {}", sessionId);
                        }
                    }
                } catch (Exception e) {
                    log.warn("메시지 해석 실패 (일반 문자열일 수 있음): {}", e.getMessage());
                }
                subject.notifyObservers(EventType.RECV, new Message<>(json));
            }
        } catch (IOException e) {
            log.error("수신 오류: {}", e.getMessage());
        } finally {
            closeRun();
        }
    }

    public void closeRun() {
        try {
            reader.close();
            //  예외를 던지면 프로그램이 종료되기 때문
        } catch (IOException ignored) {
        }
    }
}