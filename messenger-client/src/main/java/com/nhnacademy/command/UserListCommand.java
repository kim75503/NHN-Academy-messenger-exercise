package com.nhnacademy.command;

import com.fasterxml.jackson.core.type.TypeReference;
import com.nhnacademy.DTO.response.UserInfo;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.List;

public class UserListCommand implements Command {
    @Override public String name(){ return "/userlist"; }
    @Override public String help(){ return "유저 목록 조회"; }
    @Override public boolean requiresLogin(){ return true; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) throws Exception {
        Envelope<Void> req = new Envelope<>(
                new Header(MessageType.USER_LIST, Instant.now(), ctx.session().getSessionId(), null),
                null
        );

        Envelope<?> resp = ctx.api().request(req);
        if (!Boolean.TRUE.equals(resp.getHeader().getSuccess())
                || resp.getHeader().getType() != MessageType.USER_LIST) {
            return new CommandResult.Error("CLIENT.USERLIST_FAILED", "유저 목록 불러오기 실패");
        }

        List<UserInfo> users = ctx.api().convertData(resp.getData(), new TypeReference<List<UserInfo>>() {});
        ctx.eventBus().publish(new ClientEvent.UserListUpdated(users));

        return new CommandResult.Ok("유저 목록 갱신", users);
    }
}
