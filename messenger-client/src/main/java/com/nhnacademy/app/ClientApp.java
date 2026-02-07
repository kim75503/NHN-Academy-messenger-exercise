package com.nhnacademy.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.command.*;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.core.ResponseException;
import com.nhnacademy.event.EventBus;
import com.nhnacademy.net.ClientReceiver;
import com.nhnacademy.net.TcpClient;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.EnvelopeMapper;
import com.nhnacademy.state.ClientSession;

import java.util.Arrays;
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
        EventBus eventBus = new EventBus();

        CommandRegistry registry = new CommandRegistry();
        // ✅ HelpCommand는 registry를 주입받는 버전으로 바꿔야 함
        registry.register(new HelpCommand(registry));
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

            ClientReceiver receiver = new ClientReceiver(client, responseQueue, om, mapper,eventBus);
            Thread t = new Thread(receiver, "client-receiver");
            t.start();

            ClientContext ctx = new ClientContext(client, jsonCodec, om, mapper, session, responseQueue ,eventBus);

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
                    System.out.println("[클라이언트] 먼저 로그인 해주십시오. (/login <id> <pw>)");
                    continue;
                }

                // ✅ 새 구조: Scanner는 커맨드에 전달하지 않는다
                String[] argsArr = pc.args().toArray(new String[0]);

                try {
                    CommandResult result = runCommandWithNeedInput(sc, ctx, cmd, argsArr);

                    // ✅ 결과 출력(콘솔용)
                    if (result instanceof CommandResult.Ok ok) {
                        if (ok.message() != null && !ok.message().isBlank()) {
                            System.out.println(ok.message());
                        }
                    } else if (result instanceof CommandResult.Error err) {
                        System.out.println("[클라이언트] 실패: " + err.code() + " / " + err.message());
                    }

                } catch (ResponseException e) {
                    System.out.println("[클라이언트] 실패: " + e.getCode() + " / " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("[클라이언트] failed: " + e.getMessage());
                }
            }

            // (선택) receiver thread join
            // t.join(1000);
        }
    }

    /**
     * ✅ args 부족하면 NeedInput을 받아 콘솔에서 추가 입력 받고 재실행하는 헬퍼
     * - GUI에서는 이 로직이 "다이얼로그 띄우기"로 바뀌면 됨.
     */
    private static CommandResult runCommandWithNeedInput(Scanner sc, ClientContext ctx, Command cmd, String[] argsArr) throws Exception {
        CommandResult r = cmd.execute(ctx, argsArr);

        while (r instanceof CommandResult.NeedInput ni) {
            System.out.println(ni.prompt());
            System.out.print("> (추가 입력) ");

            String line = sc.nextLine();
            ParsedCommand extra = new CommandParser().parse(cmd.name() + " " + line);

            String[] extraArgs = line.trim().isEmpty() ? new String[0] : line.trim().split("\\s+");

            // 기존 argsArr 뒤에 추가 입력 args를 붙이는 방식
            String[] merged = new String[argsArr.length + extraArgs.length];
            System.arraycopy(argsArr, 0, merged, 0, argsArr.length);
            System.arraycopy(extraArgs, 0, merged, argsArr.length, extraArgs.length);

            argsArr = merged;
            r = cmd.execute(ctx, argsArr);
        }

        return r;
    }
}
