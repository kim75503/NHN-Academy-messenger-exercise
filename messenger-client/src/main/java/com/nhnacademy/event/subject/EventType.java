package com.nhnacademy.event.subject;

/**
 * 메시지 처리 이벤트 종류를 정의하는 Enum입니다.
 */
public enum EventType {
    SEND,    // 메시지 전송 이벤트
    RECV,    // 메시지 수신 이벤트
    ERROR,   // 에러 발생 이벤트
    CONNECT  // 연결 상태 변경 이벤트
}