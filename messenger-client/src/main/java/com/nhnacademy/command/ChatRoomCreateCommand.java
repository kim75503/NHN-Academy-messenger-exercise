package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatRoomCreateRequest;
import com.nhnacademy.DTO.response.ChatRoomCreateSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.io.IOException;
import java.time.Instant;
import java.util.Scanner;

public class ChatRoomCreateCommand implements  Command{
    @Override public String name(){ return "/roomcreate";}
    @Override public String help(){ return "방생성";}
    @Override public boolean requiresLogin() {return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) throws  Exception {
        System.out.print("방 이름: ");
        String roomName = sc.nextLine().trim();
        if (roomName.isBlank()) {
            System.out.println("[클라이언트] 방 이름을 입력해주세요.");
            return;
        }

        Envelope<ChatRoomCreateRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_ROOM_CREATE, Instant.now(), ctx.session().getSessionId(), null),
                new ChatRoomCreateRequest(roomName)
        );

        ChatRoomCreateSuccessData data = ctx.api().requestAndParse(req, MessageType.CHAT_ROOM_CREATE, ChatRoomCreateSuccessData.class);

        System.out.println("[클라이언트] 방 생성 성공!");
        System.out.println(" - 방 번호 : " + data.getRoomId());
        System.out.println(" - 방 이름 : " + data.getRoomName());
    }
}
