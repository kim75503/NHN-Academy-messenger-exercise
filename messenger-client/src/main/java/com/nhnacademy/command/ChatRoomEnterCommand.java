package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatRoomEnterRequest;
import com.nhnacademy.DTO.response.ChatRoomEnterSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;

public class ChatRoomEnterCommand implements Command {
    @Override public String name(){ return "/roomenter"; }
    @Override public String help(){ return "방 입장 (/roomenter <roomId>)"; }
    @Override public boolean requiresLogin(){ return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        if (args.length < 1) {
            return new CommandResult.NeedInput("사용법: /roomenter <roomId>", new String[]{"roomId"});
        }
        long roomId = Long.parseLong(args[0].trim());

        Envelope<ChatRoomEnterRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_ROOM_ENTER, Instant.now(), ctx.session().getSessionId(), null),
                new ChatRoomEnterRequest(roomId)
        );

        ChatRoomEnterSuccessData data =
                ctx.api().requestAndParse(req, MessageType.CHAT_ROOM_ENTER, ChatRoomEnterSuccessData.class);

        ctx.eventBus().publish(new ClientEvent.RoomEntered(data));
        return new CommandResult.Ok("입장 성공 roomId=" + data.getRoomId(), data);
    }
}
