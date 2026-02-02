package com.nhnacademy.event.action;

import com.nhnacademy.Message;

// 메시지 타입 정의 String X
public interface MessageAction {
    void execute(Message<?> message);
}
