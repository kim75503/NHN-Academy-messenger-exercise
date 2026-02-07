package com.nhnacademy.command;

import com.nhnacademy.DTO.request.PrivateMessageRequest;
import com.nhnacademy.DTO.response.PrivateMessageSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Arrays;

public class PrivateMessageCommand implements Command {
    @Override public String name(){ return "/w"; }
    @Override public String help(){ return "귓속말 (/w <receiverId> <message...>)"; }
    @Override public boolean requiresLogin(){ return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        if (args.length < 2) {
            return new CommandResult.NeedInput("사용법: /w <receiverId> <message...>", new String[]{"receiverId","message"});
        }

        String receiverId = args[0].trim();
        String message = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim();
        if (receiverId.isBlank() || message.isBlank()) {
            return new CommandResult.Error("CLIENT.INVALID_INPUT", "receiverId/message가 비어있음");
        }

        Envelope<PrivateMessageRequest> req = new Envelope<>(
                new Header(MessageType.PRIVATE_MESSAGE, Instant.now(), ctx.session().getSessionId(), null),
                new PrivateMessageRequest(ctx.session().getUserId(), receiverId, message)
        );

        PrivateMessageSuccessData data =
                ctx.api().requestAndParse(req, MessageType.PRIVATE_MESSAGE, PrivateMessageSuccessData.class);

        ctx.eventBus().publish(new ClientEvent.PrivateMessageSent(data));
        return new CommandResult.Ok("귓속말 전송 성공 messageId=" + data.getMessageId(), data);
    }
}
