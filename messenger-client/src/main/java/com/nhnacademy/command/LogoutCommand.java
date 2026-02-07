package com.nhnacademy.command;

import com.nhnacademy.DTO.response.LogoutSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;

public class LogoutCommand implements Command {
    @Override public String name() { return "/logout"; }
    @Override public String help() { return "로그아웃"; }
    @Override public boolean requiresLogin() { return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        Envelope<Void> req = new Envelope<>(
                new Header(MessageType.LOGOUT, Instant.now(), ctx.session().getSessionId(), null),
                null
        );

        LogoutSuccessData data = ctx.api().requestAndParse(req, MessageType.LOGOUT, LogoutSuccessData.class);

        String userId = ctx.session().getUserId();
        ctx.session().logout();
        ctx.eventBus().publish(new ClientEvent.LoginStateChanged(userId, null, false));

        return new CommandResult.Ok("로그아웃 성공: " + data.getMessage(), data);
    }
}
