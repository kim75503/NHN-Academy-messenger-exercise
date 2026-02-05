package com.nhnacademy.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.response.ChatMessageBroadcastData;
import com.nhnacademy.DTO.response.PrivateMessagePushData;
import com.nhnacademy.DTO.response.PushRoomEventData;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.EnvelopeMapper;
import com.nhnacademy.protocol.ErrorData;
import com.nhnacademy.protocol.MessageType;
import java.util.concurrent.BlockingQueue;

public class ClientReceiver implements Runnable{
    private final TcpClient client;
    private final BlockingQueue<Envelope<?>> responseQueue;
    private final ObjectMapper om;
    private final EnvelopeMapper mapper;

    private volatile boolean running = true;


    public ClientReceiver(TcpClient client, BlockingQueue<Envelope<?>> responseQueue, ObjectMapper om, EnvelopeMapper mapper){
        this.client = client;
        this.responseQueue = responseQueue;
        this.om = om;
        this.mapper =mapper;
    }

    public void stop() {running = false;}

    @Override
    public void run() {
        try {
            while (running) {
                Envelope<?> env = client.receive();
                if (env == null) break;

                if (env.getHeader() == null || env.getHeader().getType() == null) {
                    // 프로토콜 이상 - 그냥 무시하거나 로그
                    continue;
                }

                MessageType type = env.getHeader().getType();

                // ===== PUSH / BROADCAST =====
                if (isPush(type) && Boolean.TRUE.equals(env.getHeader().getSuccess())) {
                    handlePush(env, type);
                    continue;
                }

                // ===== ERROR (push 형태로 오거나, 예상치 못한 타이밍에 올 수도 있음) =====
                if (type == MessageType.ERROR) {
                    responseQueue.put(env);
                    continue;
                }

                responseQueue.put(env);
            }
        } catch (Exception e) {
            System.out.println("[클라이언트] 수신 루프 종료: " + e.getMessage());
        }
    }

    private boolean isPush(MessageType type) {
        return type == MessageType.PUSH_ROOM_ENTER
                || type == MessageType.PUSH_ROOM_EXIT
                || type == MessageType.PUSH_NEW_MESSAGE
                || type == MessageType.PUSH_PRIVATE_MESSAGE;
    }

    private void handlePush(Envelope<?> env, MessageType type) {
        System.out.println();

        if (type == MessageType.PUSH_ROOM_ENTER || type == MessageType.PUSH_ROOM_EXIT) {
            PushRoomEventData d = om.convertValue(env.getData(), PushRoomEventData.class);

            if (type == MessageType.PUSH_ROOM_ENTER) {
                System.out.printf("[알림] %s이(가) 입장 하였습니다. |%d번 방 /현재 인원 : %d|%n",
                        d.getUserId(), d.getRoomId(), d.getUserCount());
            } else {
                System.out.printf("[알림] %s이(가) 나갔습니다. |%d번 방 /남은 인원 : %d|%n",
                        d.getUserId(), d.getRoomId(), d.getUserCount());
            }

        } else if (type == MessageType.PUSH_NEW_MESSAGE) {
            ChatMessageBroadcastData d = om.convertValue(env.getData(), ChatMessageBroadcastData.class);

            System.out.printf("[%d번 방] %s : %s (messageId=%d)%n",
                    d.getRoomId(), d.getSenderId(), d.getContent(), d.getMessageId());
        } else if (type == MessageType.PUSH_PRIVATE_MESSAGE) {
            PrivateMessagePushData data =
                    om.convertValue(env.getData(), PrivateMessagePushData.class);

            System.out.println();
            System.out.println("[귓속말] " + data.getSenderId() + " -> " + data.getReceiverId()
                    + " : " + data.getContent() + " (messageId=" + data.getMessageId() + ")");
        }


        System.out.print("> ");
    }

    private ErrorData toError(Envelope<?> env) {
        try {
            return mapper.toErrorData(env);
        } catch (Exception ignore) {
            return om.convertValue(env.getData(), ErrorData.class);
        }
    }
}
