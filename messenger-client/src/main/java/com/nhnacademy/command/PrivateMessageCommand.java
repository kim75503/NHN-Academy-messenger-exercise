package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatMessageRequest;
import com.nhnacademy.DTO.request.PrivateMessageRequest;
import com.nhnacademy.DTO.response.ChatMessageSuccessData;
import com.nhnacademy.DTO.response.PrivateMessageSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Scanner;

public class PrivateMessageCommand implements Command{
    @Override public String name(){ return "/w";}
    @Override public String help(){ return "귓속말";}
    @Override public boolean requiresLogin() {return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) throws Exception{

        System.out.print("받는사람 아이디: ");
        String receiverId = sc.nextLine().trim();

        System.out.print("메시지: ");
        String message = sc.nextLine();


        Envelope<PrivateMessageRequest> req = new Envelope<>(
                new Header(MessageType.PRIVATE_MESSAGE, Instant.now(), ctx.session().getSessionId(), null),
                new PrivateMessageRequest(ctx.session().getUserId(), receiverId, message)
        );

        PrivateMessageSuccessData data = ctx.api().requestAndParse(req, MessageType.PRIVATE_MESSAGE, PrivateMessageSuccessData.class);

        System.out.println("[클라이언트] 귓속말 전송 성공! messageId=" + data.getMessageId());
    }
}
