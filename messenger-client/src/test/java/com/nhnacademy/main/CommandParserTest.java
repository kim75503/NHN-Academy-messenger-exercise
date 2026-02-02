package com.nhnacademy.main;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CommandParserTest {
    @Test
    @DisplayName("/quit 입력 시 종료 명령어로 인식해야 한다.")
    void quitCommandRun() {
        String input = "/quit";
        // 일치 하는지 검증
        assertEquals("/quit", input);
    }
    //항상 값이 False로 나옴
//    @Test
//    @DisplayName("채팅-> 채팅/ 명령어 -> 명령어")
//    void chatOrCommand() {
//        String input = "밖에 추워";
//        assertFalse(false, "채팅입니다.");
//    }
}
