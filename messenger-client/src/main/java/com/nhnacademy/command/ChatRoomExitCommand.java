package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatRoomExitRequest;
import com.nhnacademy.DTO.response.ChatRoomExitSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;

public class ChatRoomExitCommand implements Command {
    @Override public String name(){ return "/roomexit"; }
    @Override public String help(){ return "방 나가기 (/roomexit <roomId>)"; }
    @Override public boolean requiresLogin(){ return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        if (args.length < 1) {
            return new CommandResult.NeedInput("사용법: /roomexit <roomId>", new String[]{"roomId"});
        }
        long roomId = Long.parseLong(args[0].trim());

        Envelope<ChatRoomExitRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_ROOM_EXIT, Instant.now(), ctx.session().getSessionId(), null),
                new ChatRoomExitRequest(roomId)
        );

        ChatRoomExitSuccessData data =
                ctx.api().requestAndParse(req, MessageType.CHAT_ROOM_EXIT, ChatRoomExitSuccessData.class);

        ctx.eventBus().publish(new ClientEvent.RoomExited(data));
        return new CommandResult.Ok("퇴장 성공 roomId=" + data.getRoomId(), data);
    }
}
