package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatRoomEnterRequest;
import com.nhnacademy.DTO.request.ChatRoomExitRequest;
import com.nhnacademy.DTO.response.ChatRoomEnterSuccessData;
import com.nhnacademy.DTO.response.ChatRoomExitSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Scanner;

public class ChatRoomExitCommand implements Command {
    @Override public String name(){ return "/roomexit";}
    @Override public String help(){ return "방 나가기";}
    @Override public boolean requiresLogin() {return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) throws Exception{
        System.out.print("퇴장할 방 번호: ");
        long roomId = Long.parseLong(sc.nextLine().trim());
        Envelope<ChatRoomExitRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_ROOM_EXIT, Instant.now(), ctx.session().getSessionId(), null),
                new ChatRoomExitRequest(roomId)
        );

        ChatRoomExitSuccessData data = ctx.api().requestAndParse(req, MessageType.CHAT_ROOM_EXIT, ChatRoomExitSuccessData.class);

        System.out.println("[클라이언트] 채팅방 나가기 성공 - 방 번호 : "+ data.getRoomId());
        System.out.println("[클라이언트] " + data.getMessage() );

    }
}
