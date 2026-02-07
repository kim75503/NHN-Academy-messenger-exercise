package com.nhnacademy.command;

import com.nhnacademy.DTO.response.ChatRoomListSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;

public class ChatRoomListCommand implements Command {
    @Override public String name(){ return "/roomlist"; }
    @Override public String help(){ return "방 목록"; }
    @Override public boolean requiresLogin(){ return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        Envelope<Void> req = new Envelope<>(
                new Header(MessageType.CHAT_ROOM_LIST, Instant.now(), ctx.session().getSessionId(), null),
                null
        );

        ChatRoomListSuccessData data =
                ctx.api().requestAndParse(req, MessageType.CHAT_ROOM_LIST, ChatRoomListSuccessData.class);

        ctx.eventBus().publish(new ClientEvent.RoomListUpdated(data));
        return new CommandResult.Ok("방 목록 갱신", data);
    }
}
