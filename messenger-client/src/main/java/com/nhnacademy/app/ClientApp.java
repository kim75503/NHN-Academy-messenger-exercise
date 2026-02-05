package com.nhnacademy.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.request.LoginRequest;
import com.nhnacademy.DTO.request.LogoutRequest;
import com.nhnacademy.DTO.response.LoginSuccessData;
import com.nhnacademy.DTO.response.LogoutSuccessData;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.command.*;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.core.ResponseException;
import com.nhnacademy.net.ClientReceiver;
import com.nhnacademy.net.TcpClient;
import com.nhnacademy.protocol.*;
import com.nhnacademy.state.ClientSession;

import java.time.Instant;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClientApp {

    public static void main(String[] args) throws Exception {
        String host = "localhost";
        int port = 9000;

        ObjectMapper om = JsonCodec.defaultMapper();
        JsonCodec jsonCodec = new JsonCodec(om);
        EnvelopeMapper mapper = new EnvelopeMapper(om);
        ClientSession session = new ClientSession();
        BlockingQueue<Envelope<?>> responseQueue = new LinkedBlockingQueue<>();

        CommandRegistry registry = new CommandRegistry();
        registry.register(new HelpCommand());
        registry.register(new LoginCommand());
        registry.register(new LogoutCommand());
        registry.register(new UserListCommand());
        registry.register(new ChatRoomCreateCommand());
        registry.register(new ChatRoomEnterCommand());
        registry.register(new ChatRoomExitCommand());
        registry.register(new ChatRoomListCommand());
        registry.register(new ChatMessageCommand());
        registry.register(new PrivateMessageCommand());
        registry.register(new ChatHistoryCommand());

        CommandParser parser = new CommandParser();

        try (TcpClient client = new TcpClient(host, port, jsonCodec);
             Scanner sc = new Scanner(System.in)) {

            ClientReceiver receiver = new ClientReceiver(client, responseQueue, om,mapper);
            Thread t = new Thread(receiver, "client-receiver");
            t.start();

            ClientContext ctx = new ClientContext(client, jsonCodec, om, mapper, session, responseQueue);

            System.out.println("[클라이언트]가 " + host + " : " + port + "에 연결됨");
            System.out.println(registry.helpText());

            while (true) {
                System.out.print("> ");
                ParsedCommand pc = parser.parse(sc.nextLine());
                if (pc == null) continue;

                if (pc.name().equalsIgnoreCase("/exit")) {
                    receiver.stop();
                    break;
                }

                Command cmd = registry.find(pc.name());
                if (cmd == null) {
                    System.out.println("정의되지 않은 커맨드: " + pc.name());
                    System.out.println(registry.helpText());
                    continue;
                }

                if (cmd.requiresLogin() && !ctx.session().isLoggedIn()) {
                    System.out.println("[클라이언트] 먼저 로그인 해주십시오. (/login)");
                    continue;
                }

                try {
                    String[] argsArr = pc.args().toArray(new String[0]);
                    cmd.execute(ctx, sc, argsArr);

                } catch (ResponseException e) {
                    System.out.println("[클라이언트] 실패: " + e.getCode() + " / " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("[클라이언트] failed: " + e.getMessage());
                }
            }
        }
    }
}
