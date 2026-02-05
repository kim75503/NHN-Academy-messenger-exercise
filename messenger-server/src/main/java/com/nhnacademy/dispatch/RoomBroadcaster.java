package com.nhnacademy.dispatch;

import com.nhnacademy.DTO.response.PushRoomEventData;
import com.nhnacademy.auth.ConnectionRegistry;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.Set;

public class RoomBroadcaster {
    private final ConnectionRegistry registry;

    public RoomBroadcaster(ConnectionRegistry registry){
        this.registry = registry;
    }

    public void pushRoomEnter(long roomId, String enteredUserId, Set<String> participants){
        Header header = new Header(MessageType.PUSH_ROOM_ENTER, Instant.now(), null, true);
        PushRoomEventData data = new PushRoomEventData(roomId, enteredUserId, participants.size());
        Envelope<PushRoomEventData> env = new Envelope<>(header, data);

        for (String uid : participants) {
            if (uid.equals(enteredUserId)) continue; // 본인에게는 굳이 안 보내도 됨
            ClientConnection c = registry.get(uid);
            if (c != null) safeSend(c, env);
        }
    }

    public void pushRoomExit(long roomId, String exitedUserId, Set<String> participantsAfterExit) {
        Header h = new Header(MessageType.PUSH_ROOM_EXIT, Instant.now(), null, true);
        PushRoomEventData data = new PushRoomEventData(roomId, exitedUserId, participantsAfterExit.size());
        Envelope<PushRoomEventData> env = new Envelope<>(h, data);

        for (String uid : participantsAfterExit) {
            ClientConnection c = registry.get(uid);
            if (c != null) safeSend(c, env);
        }
    }

    private void safeSend(ClientConnection c, Envelope<?> env) {
        try { c.send(env); } catch (Exception ignore) {}
    }
}
