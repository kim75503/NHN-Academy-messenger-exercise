package com.nhnacademy.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.response.ChatMessageBroadcastData;
import com.nhnacademy.DTO.response.PrivateMessagePushData;
import com.nhnacademy.DTO.response.PushRoomEventData;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.event.EventBus;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.EnvelopeMapper;
import com.nhnacademy.protocol.ErrorData;
import com.nhnacademy.protocol.MessageType;

import java.util.concurrent.BlockingQueue;

public class ClientReceiver implements Runnable {
    private final TcpClient client;
    private final BlockingQueue<Envelope<?>> responseQueue;
    private final ObjectMapper om;
    private final EnvelopeMapper mapper;
    private final EventBus eventBus;

    private volatile boolean running = true;

    public ClientReceiver(TcpClient client,
                          BlockingQueue<Envelope<?>> responseQueue,
                          ObjectMapper om,
                          EnvelopeMapper mapper,
                          EventBus eventBus) {
        this.client = client;
        this.responseQueue = responseQueue;
        this.om = om;
        this.mapper = mapper;
        this.eventBus = eventBus;
    }

    public void stop() {
        running = false;
        // (선택) receive가 블로킹이면 client.close()가 필요할 수 있음
        // try { client.close(); } catch (Exception ignore) {}
    }

    @Override
    public void run() {
        try {
            while (running) {
                Envelope<?> env = client.receive();
                if (env == null) break;

                if (env.getHeader() == null || env.getHeader().getType() == null) {
                    continue;
                }

                MessageType type = env.getHeader().getType();

                // ===== PUSH / BROADCAST =====
                if (isPush(type) && Boolean.TRUE.equals(env.getHeader().getSuccess())) {
                    handlePush(env, type); // ✅ GUI로 이벤트 발행
                    continue;
                }

                // ===== ERROR =====
                if (type == MessageType.ERROR) {
                    responseQueue.put(env);
                    continue;
                }

                // ===== NORMAL RESPONSE =====
                responseQueue.put(env);
            }
        } catch (Exception e) {
            // 콘솔 출력 말고, 필요하면 이벤트로 UI에 표시할 수도 있음
            // eventBus.publish(new ClientEvent.PushSystemMessage("수신 루프 종료: " + e.getMessage()));
        }
    }

    private boolean isPush(MessageType type) {
        return type == MessageType.PUSH_ROOM_ENTER
                || type == MessageType.PUSH_ROOM_EXIT
                || type == MessageType.PUSH_NEW_MESSAGE
                || type == MessageType.PUSH_PRIVATE_MESSAGE;
    }

    private void handlePush(Envelope<?> env, MessageType type) {
        if (type == MessageType.PUSH_ROOM_ENTER || type == MessageType.PUSH_ROOM_EXIT) {
            PushRoomEventData d = om.convertValue(env.getData(), PushRoomEventData.class);
            eventBus.publish(new ClientEvent.PushRoomEvent(type, d));
            return;
        }

        if (type == MessageType.PUSH_NEW_MESSAGE) {
            ChatMessageBroadcastData d = om.convertValue(env.getData(), ChatMessageBroadcastData.class);
            eventBus.publish(new ClientEvent.PushChatMessage(d));
            return;
        }

        if (type == MessageType.PUSH_PRIVATE_MESSAGE) {
            PrivateMessagePushData d = om.convertValue(env.getData(), PrivateMessagePushData.class);
            eventBus.publish(new ClientEvent.PushPrivateMessage(d));
            return;
        }

    }

    private ErrorData toError(Envelope<?> env) {
        try {
            return mapper.toErrorData(env);
        } catch (Exception ignore) {
            return om.convertValue(env.getData(), ErrorData.class);
        }
    }
}
