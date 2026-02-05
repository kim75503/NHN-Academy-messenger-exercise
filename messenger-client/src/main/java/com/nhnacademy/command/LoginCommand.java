package com.nhnacademy.command;

import com.nhnacademy.DTO.request.LoginRequest;
import com.nhnacademy.DTO.response.LoginSuccessData;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.io.IOException;
import java.time.Instant;
import java.util.Scanner;

public class LoginCommand implements Command{
    @Override public String name() { return "/login"; }
    @Override public String help() { return "로그인";}
    @Override public boolean requiresLogin() { return false;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) throws IOException, InterruptedException {
        if(ctx.session().isLoggedIn()){
            System.out.println("[클라이언트] 이미 로그인 됨: " + ctx.session().getUserId());
            return;
        }

        System.out.print("아이디: ");
        String userId = sc.nextLine().trim();
        System.out.print("비밀번호: ");
        String password = sc.nextLine().trim();

        Envelope<LoginRequest> req = new Envelope<>(
                new Header(MessageType.LOGIN, Instant.now(), null, null),
                new LoginRequest(userId, password)
        );

        LoginSuccessData data = ctx.api().requestAndParse(req, MessageType.LOGIN, LoginSuccessData.class);
        ctx.session().login(data.getUserId(), data.getSessionId());
        System.out.println("[클라이언트] 로그인 성공!: " + data.getMessage());
        System.out.println("[클라이언트] 세션 아이디 = "+ ctx.session().getSessionId());
    }
}
