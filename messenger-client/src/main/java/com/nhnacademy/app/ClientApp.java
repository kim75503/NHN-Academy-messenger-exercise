package com.nhnacademy.app;

import com.nhnacademy.DTO.request.LoginRequest;
import com.nhnacademy.DTO.request.LogoutRequest;
import com.nhnacademy.DTO.response.LoginSuccessData;
import com.nhnacademy.DTO.response.LogoutSuccessData;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.net.TcpClient;
import com.nhnacademy.protocol.*;
import com.nhnacademy.state.ClientSession;

import java.time.Instant;
import java.util.Scanner;

public class ClientApp {

    public static void main(String[] args) throws Exception{
        String host = "localhost";
        int port = 9000;

        JsonCodec jsonCodec = new JsonCodec(JsonCodec.defaultMapper());
        EnvelopeMapper envelopeMapper = new EnvelopeMapper(JsonCodec.defaultMapper());
        ClientSession session = new ClientSession();

        try(TcpClient client = new TcpClient(host, port, jsonCodec);
            Scanner sc = new Scanner(System.in)){

            System.out.println("[클라이언트]가 " + host + " : " + port +"에 연결됨");

            System.out.print("아이디: ");
            String userId = sc.nextLine().trim();

            System.out.print("비밀번호: ");
            String password = sc.nextLine().trim();

            Envelope<LoginRequest> loginReq = new Envelope<>(
                    new Header(MessageType.LOGIN, Instant.now(), null, null),
                    new LoginRequest(userId, password)
            );
            client.send(loginReq);

            Envelope<?> loginResp = client.receive();
            if(loginResp == null){
                System.out.println("[클라이언트] 서버 접속 종료");
                return;
            }

            if(Boolean.TRUE.equals(loginResp.getHeader().getSuccess())
                && loginResp.getHeader().getType() == MessageType.LOGIN){

                LoginSuccessData data = envelopeMapper.toSuccessResponseData(MessageType.LOGIN, loginResp);

                session.login(data.getUserId(), data.getSessionId());
                System.out.println("[클라이언트] 로그인 성공!: " + data.getMessage());
                System.out.println("[클라이언트] 세션 아이디 = "+ session.getSessionId());
            }else if(loginResp.getHeader().getType() == MessageType.ERROR){
                ErrorData err = new EnvelopeMapper(JsonCodec.defaultMapper())
                        .toSuccessResponseData(MessageType.ERROR, loginResp);

                ErrorData e = JsonCodec.defaultMapper().convertValue(loginResp.getData(), ErrorData.class);
                System.out.println("[클라이언트] 로그인 실패: "+ e.getCode() + " / " + e.getMessage());
                return;
            }else {
                System.out.println("[클라이언트] 예상치 못한 응답: " + loginResp.getHeader().getType());
                return;
            }

            // User-List
            Envelope<Object> userListReq = new Envelope<>(
                    new Header(MessageType.USER_LIST, Instant.now(), session.getSessionId(), null),
                    null
            );
            client.send(userListReq);

            Envelope<?> userListResp = client.receive();
            if(userListResp != null
                    && Boolean.TRUE.equals(userListResp.getHeader().getSuccess())
                    && userListResp.getHeader().getType() == MessageType.USER_LIST){

                var users = envelopeMapper.toUserInfoList(userListResp);

                System.out.println("[클라이언트] 유저 목록: ");
                for(var u : users){
                    System.out.println(" - " + u.getId() + " ("+ u.getName() + ") online = " + u.isOnline());
                }
            }else if (userListResp != null && userListResp.getHeader().getType() == MessageType.ERROR){
                ErrorData e = JsonCodec.defaultMapper().convertValue(userListResp.getData(), ErrorData.class);
                System.out.println("[클라이언트] 유저 목록 불러오기 실패: " + e.getCode()+ " / "  + e.getMessage());
            }


            //로그아웃 테스트
            System.out.println("로그아웃 하시겠 습니까? (enter)");
            sc.nextLine();

            Envelope<LogoutRequest> logoutReq = new Envelope<>(
                    new Header(MessageType.LOGOUT, Instant.now(), session.getSessionId(), null),
                    null
            );
            client.send(logoutReq);

            Envelope<?>  logoutResp = client.receive();
            if(logoutResp != null
                    && Boolean.TRUE.equals(logoutResp.getHeader().getSuccess())
                    && logoutResp.getHeader().getType() == MessageType.LOGOUT){

                LogoutSuccessData data =
                        envelopeMapper.toSuccessResponseData(MessageType.LOGOUT, logoutResp);

                System.out.println("[클라이언트] 로그아웃 성공: " + data.getMessage());
                session.logout();
            } else if (logoutResp != null && logoutResp.getHeader().getType() == MessageType.ERROR) {
                ErrorData e = JsonCodec.defaultMapper().convertValue(logoutResp.getData(), ErrorData.class);
                System.out.println("[클라이언트] 로그아웃 실패: " + e.getCode() + " / " + e.getMessage());
            }else {
                System.out.println("[클라이언트] 예상치 못한 로그아웃 응답");
            }
        }
    }
}
