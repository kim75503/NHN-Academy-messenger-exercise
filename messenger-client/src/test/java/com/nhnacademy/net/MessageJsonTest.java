package com.nhnacademy.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.LoginRequest;
import com.nhnacademy.Message;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// 직렬화 / 역직렬화 검증
public class MessageJsonTest {
    private final ObjectMapper mapper = new ObjectMapper();
    @Test
    @DisplayName("직렬화 역직렬화 검증")
    void loginRequestSerializationTest() throws Exception {
        // 데이터
        LoginRequest login = new LoginRequest("moon", "password1234");
        Message<LoginRequest> message = new Message<>(new Message.Header("LOGIN", "NOW", null, true), login);
        // 변환
        String json = mapper.writeValueAsString(message);
        // 검증
        assertTrue(json.contains("\"userId\":\"moon\""));
        // 타입 moon은 없어야 하므로 false
        assertFalse(json.contains("\"type\":\"moon\""));
        // 타입 LOGIN은 존재 true
        assertTrue(json.contains("\"type\":\"LOGIN\""));
    }
}
