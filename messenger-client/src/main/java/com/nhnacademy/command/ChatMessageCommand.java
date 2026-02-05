package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatMessageRequest;
import com.nhnacademy.DTO.request.ChatRoomEnterRequest;
import com.nhnacademy.DTO.response.ChatMessageSuccessData;
import com.nhnacademy.DTO.response.ChatRoomEnterSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Scanner;

public class ChatMessageCommand implements Command{
    @Override public String name(){ return "/send";}
    @Override public String help(){ return "채팅 보내기";}
    @Override public boolean requiresLogin() {return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) throws Exception{

        System.out.print("방 번호: ");
        long roomId = Long.parseLong(sc.nextLine());

        System.out.print("메세지 : ");
        String message = sc.nextLine().trim();




        Envelope<ChatMessageRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_MESSAGE, Instant.now(), ctx.session().getSessionId(), null),
                new ChatMessageRequest(roomId, message)
        );

        ChatMessageSuccessData data = ctx.api().requestAndParse(req, MessageType.CHAT_MESSAGE, ChatMessageSuccessData.class);

        System.out.println("[클라이언트] 전송 성공! messageId=" + data.getMessageId());
    }
}
