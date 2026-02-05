package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatRoomCreateRequest;
import com.nhnacademy.DTO.response.ChatRoomCreateSuccessData;
import com.nhnacademy.DTO.response.ChatRoomListSuccessData;
import com.nhnacademy.DTO.response.RoomInfo;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Scanner;

public class ChatRoomListCommand implements Command {
    @Override public String name(){ return "/roomlist";}
    @Override public String help(){ return "방 목록";}
    @Override public boolean requiresLogin() {return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) throws Exception {

        Envelope<Void> req = new Envelope<>(
                new Header(MessageType.CHAT_ROOM_LIST, Instant.now(), ctx.session().getSessionId(), null),
                null
        );

        ChatRoomListSuccessData data = ctx.api().requestAndParse(req, MessageType.CHAT_ROOM_LIST, ChatRoomListSuccessData.class);

        System.out.println("[클라이언트] 방 목록");
        if(data.getRooms() == null || data.getRooms().isEmpty()){
            System.out.println(" - (없음)");
        } else {
            for(var r : data.getRooms()){
                String members = (r.getParticipants() == null || r.getParticipants().isEmpty()) ? "{}"
                        : "{" + String.join(", ", r.getParticipants()) + "}";

                System.out.printf(" - %s | %-10s | 참여자 = %d명 | 맴버 : %s%n", r.getRoomId(), r.getRoomName(), r.getUserCount(),members);
            }
        }

    }
}
