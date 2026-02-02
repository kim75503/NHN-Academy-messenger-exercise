package com.nhnacademy;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
// 서버 로그인에 응답
public class LoginResponse {
    // 성공 여부 체크
    private boolean success;
    // 메시지
    private String message;
}
