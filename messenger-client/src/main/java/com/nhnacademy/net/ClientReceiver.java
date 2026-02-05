package com.nhnacademy.net;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.response.PushRoomEventData;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.MessageType;
import java.util.concurrent.BlockingQueue;

public class ClientReceiver implements Runnable{
    private final TcpClient client;
    private final BlockingQueue<Envelope<?>> responseQueue;
    private volatile boolean running = true;
    private final ObjectMapper om;

    public ClientReceiver(TcpClient client, BlockingQueue<Envelope<?>> responseQueue, ObjectMapper om){
        this.client = client;
        this.responseQueue = responseQueue;
        this.om = om;
    }

    public void stop() {running = false;}

    @Override
    public void run(){
        try{
            while (running){
                Envelope<?> env = client.receive();
                if(env == null) break;;

                MessageType t = env.getHeader().getType();
                if(t == MessageType.PUSH_ROOM_ENTER || t == MessageType.PUSH_ROOM_EXIT || t == MessageType.PUSH_NEW_MESSAGE){
                    handlePush(env);
                }else{
                    responseQueue.put(env);
                }
            }
        }catch (Exception e){
        }
    }

    private void handlePush(Envelope<?> env) {
        MessageType t = env.getHeader().getType();
        PushRoomEventData d =
                om.convertValue(env.getData(), PushRoomEventData.class);

        if (t == MessageType.PUSH_ROOM_ENTER) {
            System.out.printf(
                    "%n[알림] %s이(가) 입장 하였습니다. |%d번 : 방 /현재 인원 : %d|%n> ",
                    d.getUserId(), d.getRoomId(), d.getUserCount()
            );
        } else if (t == MessageType.PUSH_ROOM_EXIT) {
            System.out.printf(
                    "%n[알림] %s이(가) 나갔습니다. |%d번 : 방 /남은 인원 : %d|%n> ",
                    d.getUserId(), d.getRoomId(), d.getUserCount()
            );
        }
    }
}
