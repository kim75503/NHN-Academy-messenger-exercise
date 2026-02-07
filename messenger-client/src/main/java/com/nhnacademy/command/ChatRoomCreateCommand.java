package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatRoomCreateRequest;
import com.nhnacademy.DTO.response.ChatRoomCreateSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;

public class ChatRoomCreateCommand implements Command {
    @Override public String name(){ return "/roomcreate"; }
    @Override public String help(){ return "방생성 (/roomcreate <roomName>)"; }
    @Override public boolean requiresLogin(){ return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        if (args.length < 1) {
            return new CommandResult.NeedInput("사용법: /roomcreate <roomName>", new String[]{"roomName"});
        }
        String roomName = String.join(" ", args).trim();
        if (roomName.isBlank()) {
            return new CommandResult.Error("CLIENT.INVALID_INPUT", "roomName이 비어있음");
        }

        Envelope<ChatRoomCreateRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_ROOM_CREATE, Instant.now(), ctx.session().getSessionId(), null),
                new ChatRoomCreateRequest(roomName)
        );

        ChatRoomCreateSuccessData data =
                ctx.api().requestAndParse(req, MessageType.CHAT_ROOM_CREATE, ChatRoomCreateSuccessData.class);

        ctx.eventBus().publish(new ClientEvent.RoomCreated(data));
        return new CommandResult.Ok("방 생성 성공: " + data.getRoomName(), data);
    }
}
