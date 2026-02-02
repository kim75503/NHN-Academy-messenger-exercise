package com.nhnacademy.event.action.impl;


import com.nhnacademy.Message;
import com.nhnacademy.event.action.MessageAction;
import com.nhnacademy.ui.form.MessageClientForm;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RecvMessageAction implements MessageAction {
    private final MessageClientForm messageClientForm;

    public RecvMessageAction (MessageClientForm messageClientForm) {
        this.messageClientForm = messageClientForm;
    }

    @Override
    public void execute(Message<?> message) {
        //Message.getData()-> 채팅 내용 추출
        Object data = message.getData();
        if (data != null) {
            String chatContent = data.toString();
            messageClientForm.appendMessage("[서버]: " + chatContent);
        }
    }
}
