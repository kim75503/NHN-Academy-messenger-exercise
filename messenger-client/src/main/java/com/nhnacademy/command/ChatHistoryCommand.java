package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatMessageHistoryRequest;
import com.nhnacademy.DTO.response.ChatMessageHistorySuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;

public class ChatHistoryCommand implements Command {
    @Override public String name(){ return "/history"; }
    @Override public String help(){ return "기록 조회 (/history <roomId> [limit=50] [beforeMessageId])"; }
    @Override public boolean requiresLogin(){ return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        if (args.length < 1) {
            return new CommandResult.NeedInput("사용법: /history <roomId> [limit=50] [beforeMessageId]", new String[]{"roomId","limit?","beforeMessageId?"});
        }

        long roomId = Long.parseLong(args[0].trim());
        int limit = (args.length >= 2) ? Integer.parseInt(args[1].trim()) : 50;
        Long before = (args.length >= 3) ? Long.parseLong(args[2].trim()) : null;

        Envelope<ChatMessageHistoryRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_MESSAGE_HISTORY, Instant.now(), ctx.session().getSessionId(), null),
                new ChatMessageHistoryRequest(roomId, limit, before)
        );

        ChatMessageHistorySuccessData data =
                ctx.api().requestAndParse(req, MessageType.CHAT_MESSAGE_HISTORY, ChatMessageHistorySuccessData.class);

        ctx.eventBus().publish(new ClientEvent.ChatHistoryLoaded(data));
        return new CommandResult.Ok("기록 로드 roomId=" + roomId + " (hasMore=" + data.isHasMore() + ")", data);
    }
}
