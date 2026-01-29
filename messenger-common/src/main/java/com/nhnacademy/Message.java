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

// <T> 메시지 타입별 가변 데이터 제네릭
public class Message<T> {
    private Header header;
    private T data;

    public Message() {}
    // 생성자
    public Message(Header header, T data) {
        this.header = header;
        this.data = data;
    }
    // 게터 -> 어노테이션 대체
    public Header getHeader() {
        return header;
    }
    public T getData() {
        return data;
    }
    // 세터
    public void setHeader(Header header) {
        this.header = header;
    }
    public void setData(T data) {
        this.data = data;
    }
    // Header
    public static class Header{
        private String type;
        //ISO 8601 형식: 2024-01-09T12:00:00Z
        private String timestamp;
        private String sessionId;
        // 성공 여부
        private Boolean success;

        public Header() {}

        public Header(String type, String timestamp, String sessionId, Boolean success) {
            this.type = type;
            this.timestamp = timestamp;
            this.sessionId = sessionId;
            this.success = success;
        }
        // 게터 -> 어노테이션 대체
        public String getType() {
            return type;
        }
        public String getTimestamp() {
            return timestamp;
        }
        public String getSessionId() {
            return sessionId;
        }
        public boolean getSuccess() {
            return success;
        }

    }
}
