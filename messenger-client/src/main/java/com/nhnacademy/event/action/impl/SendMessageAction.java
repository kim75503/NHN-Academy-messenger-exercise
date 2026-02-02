package com.nhnacademy.event.action.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.Message;
import com.nhnacademy.event.action.MessageAction;
import lombok.extern.slf4j.Slf4j;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

@Slf4j
public class SendMessageAction implements MessageAction {
    private final PrintWriter printWriter;
    private final ObjectMapper objectMapper;

    public SendMessageAction(PrintWriter printWriter, ObjectMapper objectMapper) {
        this.printWriter = printWriter;
        this.objectMapper = objectMapper;
    }

    @Override
    public void execute(Message<?> message) { // 이제 String이 아닌 Message 객체를 받습니다.
        try {
            // 1. 객체를 JSON 문자열로 변환
            String jsonPayload = objectMapper.writeValueAsString(message);

            // 2. API 문서 규격: Length-Prefix 적용 (UTF-8 바이트 길이 계산)
            byte[] bytes = jsonPayload.getBytes(StandardCharsets.UTF_8);
            String lengthHeader = "message-length: " + bytes.length;

            // 3. 전송: 헤더 전송 후 페이로드 전송
            printWriter.println(lengthHeader); // message-length: [길이]
            printWriter.println(jsonPayload);   // JSON 데이터

            log.info("메시지 전송 성공: {}", lengthHeader);
        } catch (Exception e) {
            log.error("메시지 전송 중 오류 발생: {}", e.getMessage());
        }
    }
}