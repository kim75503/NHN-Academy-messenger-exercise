package com.nhnacademy.command;

import com.nhnacademy.DTO.request.LoginRequest;
import com.nhnacademy.DTO.response.LoginSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;

public class LoginCommand implements Command {
    @Override public String name() { return "/login"; }
    @Override public String help() { return "로그인 (/login <id> <pw>)"; }
    @Override public boolean requiresLogin() { return false; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        if (ctx.session().isLoggedIn()) {
            return new CommandResult.Ok("이미 로그인됨: " + ctx.session().getUserId(), null);
        }

        if (args.length < 2) {
            return new CommandResult.NeedInput("사용법: /login <userId> <password>", new String[]{"userId", "password"});
        }

        String userId = args[0].trim();
        String password = args[1].trim();

        Envelope<LoginRequest> req = new Envelope<>(
                new Header(MessageType.LOGIN, Instant.now(), null, null),
                new LoginRequest(userId, password)
        );

        LoginSuccessData data = ctx.api().requestAndParse(req, MessageType.LOGIN, LoginSuccessData.class);
        ctx.session().login(data.getUserId(), data.getSessionId());

        ctx.eventBus().publish(new ClientEvent.LoginStateChanged(data.getUserId(), data.getSessionId(), true));
        return new CommandResult.Ok("로그인 성공: " + data.getMessage(), data);
    }
}
