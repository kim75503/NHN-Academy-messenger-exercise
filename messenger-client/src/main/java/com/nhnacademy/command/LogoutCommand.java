package com.nhnacademy.command;

import com.nhnacademy.DTO.response.LoginSuccessData;
import com.nhnacademy.DTO.response.LogoutSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Scanner;

public class LogoutCommand implements Command{
    @Override public String name() {return "/logout";}
    @Override public String help() {return "로그아웃";}
    @Override public boolean requiresLogin(){ return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args)throws Exception{
        Envelope<Void> req = new Envelope<>(
                new Header(MessageType.LOGOUT, Instant.now(), ctx.session().getSessionId(), null),
                null
        );

        LogoutSuccessData data = ctx.api().requestAndParse(req, MessageType.LOGOUT, LogoutSuccessData.class);

        System.out.println("[클라이언트] 로그아웃 성공: " + data.getMessage());
        ctx.session().logout();
    }
}
