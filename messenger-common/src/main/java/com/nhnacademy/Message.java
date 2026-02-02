package com.nhnacademy;

/*
header, data
제네릭 T -> type
header -> type, timestamp, sessionID, success 필드
Data -> 채팅, 로그인
-> 어노테이션 @Getter 사용
timestamp: 2024-01-09T12:00:00Z 같은 ISO 8601 형식이므로 일단 String으로 처리하거나 LocalDateTime을 고려
성공 여부 : boolean
sessionId => String
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor // 기본 생성자 생성
// <T> 메시지 타입별 가변 데이터 제네릭
public class Message<T> {
    private Header header;
    private T data;
    // 생성자

    public Message(T data) {
        this.data = data;
    }

    public Message(Header header, T data) {
        this.header = header;
        this.data = data;
    }

    // Header
    @Getter
    @Setter
    @NoArgsConstructor
    public static class Header {
        private String type;
        //ISO 8601 형식: 2024-01-09T12:00:00Z
        private String timestamp;
        private String sessionId;
        // 성공 여부
        private Boolean success;

        // 생성자
        public Header(String type, String timestamp, String sessionId, Boolean success) {
            this.type = type;
            this.timestamp = timestamp;
            this.sessionId = sessionId;
            this.success = success;
        }
    }
}
