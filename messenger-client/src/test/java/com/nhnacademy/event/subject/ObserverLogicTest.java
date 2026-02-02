package com.nhnacademy.event.subject;

import com.nhnacademy.Message;
import com.nhnacademy.event.action.MessageAction;
import com.nhnacademy.event.observer.impl.MessageSendObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class ObserverLogicTest {
    private Subject subject;
    private AtomicBoolean isCalled; // 실행 여부

    @BeforeEach
    void setUp() {
        subject = new MessageSubject();
        isCalled = new AtomicBoolean(false);
    }

    @Test
    @DisplayName("SEND -> MessageObserver 발생")
    void sendEventRunObserver() {

        MessageAction testAction = (message) -> isCalled.set(true);
        subject.register(EventType.SEND, new MessageSendObserver(testAction));
        // SEND 실행
        subject.notifyObservers(EventType.SEND, new Message<>("Test Message"));
        assertTrue(isCalled.get(), "SEND 옵저버가 호출되지 않았습니다.");
    }

    @Test
    @DisplayName("다른 Type RECV -> MessageObserver 발생 X")
    void otherEventNotSendObserver() {
        // Type = SEND
        MessageAction testAction = (message) -> isCalled.set(true);
        subject.register(EventType.SEND, new MessageSendObserver(testAction));
        // RECV 실행
        subject.notifyObservers(EventType.RECV, new Message<>("Other Message"));
        assertFalse(isCalled.get(), "등록되지 않은 이벤트 타입에 옵저버가 반응했습니다.");
    }
}