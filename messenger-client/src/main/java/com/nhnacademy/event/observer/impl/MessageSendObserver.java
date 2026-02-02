package com.nhnacademy.event.observer.impl;

import com.nhnacademy.Message;
import com.nhnacademy.event.action.MessageAction;
import com.nhnacademy.event.observer.Observer;

public class MessageSendObserver implements  Observer{
    private final MessageAction messageAction;

    public MessageSendObserver(MessageAction messageAction) {
        this.messageAction = messageAction;
    }
    @Override
    public void update(Message<?> message) {
        messageAction.execute(message);
    }
}
