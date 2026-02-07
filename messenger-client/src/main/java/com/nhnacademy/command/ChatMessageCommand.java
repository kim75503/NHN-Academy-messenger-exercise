package com.nhnacademy.command;

import com.nhnacademy.DTO.request.ChatMessageRequest;
import com.nhnacademy.DTO.response.ChatMessageSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Arrays;

public class ChatMessageCommand implements Command {
    @Override public String name(){ return "/send"; }
    @Override public String help(){ return "채팅 보내기 (/send <roomId> <message...>)"; }
    @Override public boolean requiresLogin(){ return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        if (args.length < 2) {
            return new CommandResult.NeedInput("사용법: /send <roomId> <message...>", new String[]{"roomId","message"});
        }
        long roomId = Long.parseLong(args[0].trim());
        String message = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim();
        if (message.isBlank()) {
            return new CommandResult.Error("CLIENT.INVALID_INPUT", "message가 비어있음");
        }

        Envelope<ChatMessageRequest> req = new Envelope<>(
                new Header(MessageType.CHAT_MESSAGE, Instant.now(), ctx.session().getSessionId(), null),
                new ChatMessageRequest(roomId, message)
        );

        ChatMessageSuccessData data =
                ctx.api().requestAndParse(req, MessageType.CHAT_MESSAGE, ChatMessageSuccessData.class);

        ctx.eventBus().publish(new ClientEvent.ChatMessageSent(data));
        return new CommandResult.Ok("전송 성공 messageId=" + data.getMessageId(), data);
    }
}
