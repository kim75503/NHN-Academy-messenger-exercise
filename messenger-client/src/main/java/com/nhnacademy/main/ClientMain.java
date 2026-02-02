package com.nhnacademy.main;

import com.nhnacademy.LoginRequest;
import com.nhnacademy.Message;
import com.nhnacademy.event.action.impl.ConsoleRecvAction;
import com.nhnacademy.event.observer.impl.MessageRecvObserver;
import com.nhnacademy.event.subject.EventType;
import com.nhnacademy.runable.MessageClient;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class ClientMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println(" ===== NHN 아카데미 메신져 =====");

        try {
            // 로그인 입력 정보 받기
            System.out.print("Id: ");
            String userId = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();
            // 통신 실행
            MessageClient client = new MessageClient("localhost", 12345);
            new Thread(client).start();
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().isInterrupted();
            }
            // 수신 옵져버
            client.getSubject().register(EventType.RECV, new MessageRecvObserver(new ConsoleRecvAction()));
            // 타임스탬프
            // 로그인 리퀘스트 정보 받기
            LoginRequest loginRequest = new LoginRequest(userId, password);
            String isoTimestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

            Message.Header header = new Message.Header(
                    "LOGIN_REQUEST", // 메시지 타입
                    isoTimestamp,    // 여기에 사용!
                    null,            // sessionId
                    true             // success
            );

            // 메시지 전송
            Message<LoginRequest> loginRequestMessage = new Message<>(header, loginRequest);

            //로그인 요청 메시지
            client.getSubject().notifyObservers(EventType.SEND, loginRequestMessage);
            log.info("로그인 요청 전송");
            //->>> 테스트 <<<- 임시 로그인 요청 코드
            log.info("로그인 요청 전송");
            log.info("테스트를 위해 가짜 세션 생성합니다.");
            com.nhnacademy.session.SessionManager.getInstance().setSessionId("test-session-123");
            log.info("현재 세션 ID: {}",com.nhnacademy.session.SessionManager.getInstance().getSessionId());

            // 채팅 시작
            // console 기반
            System.out.println("채팅을 시작합니다.");
            while(true) {
                System.out.print(">");
                String input = scanner.nextLine();
                // /quit -> 종료
                if("/quit".equals(input)) {
                    log.info("대화가 종료됩니다.");
                    break;
                }
                // 명령어인지 확인 CommandParser
                if (input.startsWith("/")) {
                    log.info("명령어 감지: {}", input);
                    CommandParser.execute(client, input);
                } else {
                    // 일반 메시지 전송
                    client.getSubject().notifyObservers(EventType.SEND, new Message<>(input));
                }
            }// /quit -> 프로세스 종료
            System.exit(0);
        } catch (Exception e) {
            log.error("클라이언트 오류 발생: ", e);
        }
    }

}
