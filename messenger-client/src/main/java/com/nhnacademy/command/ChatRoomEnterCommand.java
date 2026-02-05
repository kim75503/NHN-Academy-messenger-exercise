package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatRoomCreateRequest;
import com.nhnacademy.DTO.request.ChatRoomEnterRequest;
import com.nhnacademy.DTO.response.ChatRoomCreateSuccessData;
import com.nhnacademy.DTO.response.ChatRoomEnterSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Scanner;

public class ChatRoomEnterCommand implements Command {
    @Override public String name(){ return "/roomenter";}
    @Override public String help(){ return "방 입장";}
    @Override public boolean requiresLogin() {return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) throws Exception{
        System.out.print("입장할 방 번호: ");
        long roomId = Long.parseLong(sc.nextLine().trim());

        Envelope<ChatRoomEnterRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_ROOM_ENTER, Instant.now(), ctx.session().getSessionId(), null),
                new ChatRoomEnterRequest(roomId)
        );

        ChatRoomEnterSuccessData data = ctx.api().requestAndParse(req, MessageType.CHAT_ROOM_ENTER, ChatRoomEnterSuccessData.class);

        System.out.println("[클라이언트] 채팅방 입장 성공 - 방 번호 : "+ data.getRoomId());
        System.out.println("[클라이언트] 현재 참여자 : " );
        for(String u : data.getUsers()){
            System.out.printf(" - %s%n", u);
        }
    }
}
