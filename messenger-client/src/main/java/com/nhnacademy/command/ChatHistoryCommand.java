package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatMessageHistoryRequest;
import com.nhnacademy.DTO.request.ChatMessageRequest;
import com.nhnacademy.DTO.response.ChatMessageHistorySuccessData;
import com.nhnacademy.DTO.response.ChatMessageSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Scanner;

public class ChatHistoryCommand implements Command {
    @Override public String name(){ return "/history";}
    @Override public String help(){ return "메세지 기록 조회";}
    @Override public boolean requiresLogin() {return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) throws Exception{
        System.out.print("방 번호: ");
        long roomId = Long.parseLong(sc.nextLine());

        System.out.print("limit (enter=50): ");
        String limitLine = sc.nextLine().trim();
        int limit = limitLine.isEmpty() ? 50 : Integer.parseInt(limitLine);

        System.out.print("beforeMessageId (enter=없음): ");
        String beforeLine = sc.nextLine().trim();
        Long before = beforeLine.isEmpty() ? null : Long.parseLong(beforeLine);

        Envelope<ChatMessageHistoryRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_MESSAGE_HISTORY, Instant.now(), ctx.session().getSessionId(), null),
                new ChatMessageHistoryRequest(roomId, limit, before)
        );

        ChatMessageHistorySuccessData data = ctx.api().requestAndParse(req, MessageType.CHAT_MESSAGE_HISTORY, ChatMessageHistorySuccessData.class);

        System.out.println("[클라이언트]"+ data.getRoomId()
                + "번 방 기록 (hasMore=" + data.isHasMore() + ")");
        for (var m : data.getMessages()) {
            System.out.println(" - (" + m.getMessageId() + ") " + m.getSenderId()
                    + " : " + m.getContent());
        }
    }
}
