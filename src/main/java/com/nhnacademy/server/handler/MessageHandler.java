package com.nhnacademy.server.handler;

public class MessageHandler {

    public static void main(String[] args) {
        System.out.println("=== MessageHandler 테스트 시작 ===");

        System.out.println("MessageHandler 로딩됨");
        System.out.println("handle() 호출 가정");

        System.out.println("클라이언트 세션: test-session");
        System.out.println("메시지 타입: LOGIN");
        System.out.println("payload: { username: minseo }");

        System.out.println("=== MessageHandler 테스트 끝 ===");
    }
}
