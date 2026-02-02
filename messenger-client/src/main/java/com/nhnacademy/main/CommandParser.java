package com.nhnacademy.main;

import com.nhnacademy.Message;
import com.nhnacademy.runable.MessageClient;
import com.nhnacademy.session.SessionManager;
import com.nhnacademy.event.subject.EventType;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


// 기능 구현
@Slf4j
public class CommandParser {
    public static void execute(MessageClient client, String input) {
        String sessionId = SessionManager.getInstance().getSessionId();
        String timestamp = LocalDateTime.now().toString();
        // 공백 기준 파싱 [] [] []
        String[] parts = input.split(" ", 3);
        // /command가 대문자든 소문자든 -> 입력은 소문자로
        String command = parts[0].toLowerCase();

        switch (command) {
            // /list 방 목록 조회
            case "/list":
                // parts[0] 임
                Message.Header listHeader = new Message.Header("ROOM_LIST_REQUEST", timestamp, sessionId, true);
                client.getSubject().notifyObservers(EventType.SEND, new Message<>(listHeader, "List"));
                log.info("채팅방 목록 요청.");
                break;

        // /create [방 이름] -> 방 생성
            // Error -> 시스템 중단 정도
            // WARN -> 주의
            // INFO -> 정상적 흐름 일시
            // DEBUG -> 데이터 확인이 필요할때
            // TRACE -> 데이터들 추적
            case "/create":
                // 명령어를 /create 라고만 썻는지
                // /create 토요일 5 ->
                // parts[0] : /create -> 명령어
                // parts[1] : "토요일" -> 방 이름
                // parts[2] : "5" -> 인원
                if (parts.length < 2) {
                    // 그룹 채팅 - 생성 2 -> 1:1 채팅
                    log.warn("명령어: /create [방이름] [인원수(3이상)]");
                    break;
                }
                String roomName = parts[1];
                // 인원수 결정 -> 미 입력 시 -> 기본 값 10
                int capacity = (parts.length == 3) ? Integer.parseInt(parts[2]): 10;
                // success: true -> 방 생성 성공 / false -> 방 생성 실패
                Message.Header createHeader = new Message.Header("ROOM_CREATE_REQUEST", timestamp, sessionId, true);
                Map<String, Object> createData = new HashMap<>();
                createData.put("roomName", roomName);
                createData.put("capacity", capacity);
                client.getSubject().notifyObservers(EventType.SEND, new Message<>(createHeader, createData));
                log.info("방 생성 요청: {} (최대 {}명)", roomName, capacity);
                break;

                // /join [방 ID] -> 방 입장
                // parts[0] : "/join" -> 명령어
                // parts[1] : "room123" -> 방 ID or 이름
            case "/join":
                if (parts.length < 2) {
                    log.warn("명령어: /join [방 이름 or ID]");
                    break;
                }
                // 방 1번, 2번 그런 식
                String roomId = parts[1];
                Message.Header joinHeader = new Message.Header("ROOM_JOIN_REQUEST", timestamp, sessionId, true);
                // 방 구성
                Map<String, String> joinData = new HashMap<>();
                joinData.put("roomId", roomId);
                client.getSubject().notifyObservers(EventType.SEND, new Message<>(joinHeader, joinData));
                log.info("방 입장 요청: {}", roomId);
                break;

                // w [아이디] [메시지]
                // parts[0] : "/w" -> 명령어
                // parts[1] : "Id12" -> 메시지 받을 아이디
                // parts[2] : "배고파" -> 보낼 메시지
            case "/w":
                if(parts.length < 3){ // 아디와 메시지 둘다 존재 해야 함
                    log.warn("명령어: /w [아이디] [메시지]");
                    break;
                }
                String receiverId = parts[1]; // 수신자
                String whisperChat = parts[2]; // 메시지 내용
                Message.Header whisperHeader = new Message.Header("WHISPER_REQUEST", timestamp, sessionId, true);
                Map<String, String> whisperData = new HashMap<>();
                whisperData.put("receiverId", receiverId);
                whisperData.put("content", whisperChat);

                client.getSubject().notifyObservers(EventType.SEND, new Message<>(whisperHeader, whisperData));
                log.info("귓말: To.{} - {}", receiverId, whisperChat);

        // /userList -> 사용자 목록
            case "/users":
                // parts[0] 만 사용
                Message.Header userListHeader = new Message.Header("USER_LIST_REQUEST", timestamp, sessionId, true);
                // 사용자 목록은 추가 데이터 없이 요청만 보내는 경우가 많습니다.
                client.getSubject().notifyObservers(EventType.SEND, new Message<>(userListHeader, "REQUEST_USERS"));
                log.info("전체 사용자 목록을 요청했습니다.");
                break;
        // history -> 메시지 기록 조회
            case "/history":
                // parts[0] 만 사용
                Message.Header historyHeader = new Message.Header("MESSAGE_HISTORY_REQUEST", timestamp, sessionId, true);
                // 필요 시 방 ID 등을 추가 데이터로 넣을 수 있습니다.
                client.getSubject().notifyObservers(EventType.SEND, new Message<>(historyHeader, "REQUEST_HISTORY"));
                log.info("이전 대화 기록 조회를 요청했습니다.");
                break;
        }
    }
}