package com.nhnacademy.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.command.*;
import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.EventBus;
import com.nhnacademy.gui.CommandExecutor;
import com.nhnacademy.gui.DiscordFrame;
import com.nhnacademy.net.ClientReceiver;
import com.nhnacademy.net.TcpClient;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.EnvelopeMapper;
import com.nhnacademy.state.ClientSession;

import javax.swing.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class GuiClientApp {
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

        TcpClient client = new TcpClient(host, port, jsonCodec);
        ClientReceiver receiver = new ClientReceiver(client, responseQueue, om, mapper,eventBus);
        Thread t = new Thread(receiver, "client-receiver");
        t.start();

        // ✅ ClientContext에 eventBus를 넣는 생성자로 바꿔야 함 (ctx.eventBus() 필요)
        ClientContext ctx = new ClientContext(client, jsonCodec, om, mapper, session, responseQueue, eventBus);

        CommandExecutor executor = new CommandExecutor();

        SwingUtilities.invokeLater(() -> {
            DiscordFrame frame = new DiscordFrame(ctx, registry, executor, eventBus);
            frame.setVisible(true);
        });
    }
}
