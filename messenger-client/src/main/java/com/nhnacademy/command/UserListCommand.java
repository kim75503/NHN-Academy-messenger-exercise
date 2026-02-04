package com.nhnacademy.command;

import com.fasterxml.jackson.core.type.TypeReference;
import com.nhnacademy.DTO.response.UserInfo;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.List;
import java.util.Scanner;

public class UserListCommand implements Command{
    @Override public String name(){ return "/userlist";};
    @Override public String help(){ return "유저 목록 조회";}
    @Override public boolean requiresLogin() { return true;}

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args)throws Exception{

        Envelope<Void> req = new Envelope<>(
                new Header(MessageType.USER_LIST, Instant.now(), ctx.session().getSessionId(), null),
                null
        );

        Envelope<?> resp = ctx.api().request(req);

        if(!Boolean.TRUE.equals(resp.getHeader().getSuccess())
                ||resp.getHeader().getType() != MessageType.USER_LIST){
            throw new RuntimeException("[클라이언트] 유저 목록 불러오기 실패");
        }

        List<UserInfo> users = ctx.api().convertData(resp.getData(), new TypeReference<List<UserInfo>>() {});

        System.out.println("[클라이언트] 유저 목록: ");
        for(UserInfo u : users){
            System.out.println(" - " + u.getId() + " ("+ u.getName() + ") 접속상태 = " + (u.isOnline() ? "온라인" : "오프라인"));
        }
    }
}
