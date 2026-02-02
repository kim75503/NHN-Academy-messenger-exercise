package com.nhnacademy.event.action.impl;

import com.nhnacademy.Message;
import com.nhnacademy.event.action.MessageAction;

public class ConsoleRecvAction implements MessageAction {
    @Override
    public void execute(Message<?> message) {
        // message.getData() -> 실제 메시지 데이터
        if (message.getData() != null) {
            System.out.println("\n[서버]: " + message.getData());
            System.out.println("> ");
        }
    }
}
