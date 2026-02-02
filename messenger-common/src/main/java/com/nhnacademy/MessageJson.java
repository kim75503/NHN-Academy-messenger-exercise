package com.nhnacademy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class MessageJson {
    // Jackson의 핵심 객체입니다.
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule()); // 날짜 처리를 위해 추가

    // 객체를 JSON 문자열로 변환 (직렬화)
    public static String write(Message<?> message) throws JsonProcessingException {
        return objectMapper.writeValueAsString(message);
    }

    // JSON 문자열을 객체로 변환 (역직렬화)
    public static Message<?> parse(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, Message.class);
    }
}