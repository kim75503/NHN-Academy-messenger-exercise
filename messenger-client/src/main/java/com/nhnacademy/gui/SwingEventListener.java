package com.nhnacademy.gui;

import com.nhnacademy.DTO.response.*;
import com.nhnacademy.event.ClientEvent;
import com.nhnacademy.event.ClientEventListener;
import com.nhnacademy.protocol.MessageType;

import java.util.ArrayList;
import java.util.List;

public class SwingEventListener implements ClientEventListener {

    private final DiscordFrame frame;

    public SwingEventListener(DiscordFrame frame) {
        this.frame = frame;
    }

    @Override
    public void onEvent(ClientEvent event) {
        if (event instanceof ClientEvent.RoomListUpdated e) {
            ChatRoomListSuccessData data = (ChatRoomListSuccessData) e.data();
            // display string 형태를 GUI가 파싱 가능하게 맞춰주자: "roomId roomName (userCount)"
            List<String> rooms = new ArrayList<>();
            for (var r : data.getRooms()) {
                rooms.add(r.getRoomId() + "  " + r.getRoomName() + " (" + r.getUserCount() + ")");
            }
            frame.setRoomsFromDisplayStrings(rooms);
            return;
        }

        if (event instanceof ClientEvent.PushRoomEvent e) {
            var type = e.type();              // PUSH_ROOM_ENTER / PUSH_ROOM_EXIT
            var d = e.data();                 // PushRoomEventData (userId, roomId, userCount)

            Long cur = frame.getCurrentRoomId();
            if (cur != null && cur.equals(d.getRoomId())) {
                if (type == MessageType.PUSH_ROOM_ENTER) {
                    frame.addRoomUser(d.getUserId());
                    frame.appendMessage("[알림] " + d.getUserId() + " 님이 입장했습니다.");
                } else if (type == MessageType.PUSH_ROOM_EXIT) {
                    frame.removeRoomUser(d.getUserId());
                    frame.appendMessage("[알림] " + d.getUserId() + " 님이 퇴장했습니다.");
                }
            }
            return;
        }



        if (event instanceof ClientEvent.ChatHistoryLoaded e) {
            ChatMessageHistorySuccessData data = (ChatMessageHistorySuccessData) e.data();
            List<String> msgs = new ArrayList<>();
            for (var m : data.getMessages()) {
                msgs.add("[" + m.getTimestamp() + "] " + m.getSenderId() + ": " + m.getContent());
            }
            frame.setMessages(msgs);
            return;
        }

        if (event instanceof ClientEvent.HelpRequested e) {
            frame.appendMessage("[help]\n" + e.helpText());
        }
        // SwingEventListener.onEvent(...)에 추가

        if (event instanceof ClientEvent.PushChatMessage e) {
            ChatMessageBroadcastData d = (ChatMessageBroadcastData) e.data();

            // ✅ 디스코드처럼 "현재 방만" 보여주고 싶으면 roomId 체크
            // if (!Objects.equals(frame.getCurrentRoomId(), d.getRoomId())) return;

            frame.appendMessage(String.format("[%d] %s : %s (messageId=%d)",
                    d.getRoomId(), d.getSenderId(), d.getContent(), d.getMessageId()));
            return;
        }

        if (event instanceof ClientEvent.PushPrivateMessage e) {
            PrivateMessagePushData d = (PrivateMessagePushData) e.data();
            frame.onDmReceived(d.getSenderId(), d.getContent(), d.getMessageId());
            return;
        }

        if (event instanceof ClientEvent.PrivateMessageSent e) {
            PrivateMessageSuccessData d = (PrivateMessageSuccessData) e.data();

            frame.onDmSent(d.getReceiverId(), d.getMessage(), d.getMessageId());
            return;
        }

        if (event instanceof ClientEvent.RoomEntered e) {
            ChatRoomEnterSuccessData data = (ChatRoomEnterSuccessData) e.data();

            // users는 ["alice","bob"] 같은 형식일 확률 높음
            frame.setRoomUsers(data.getUsers());
            return;
        }

        if (event instanceof ClientEvent.UserListUpdated e) {
            @SuppressWarnings("unchecked")
            java.util.List<UserInfo> users = (java.util.List<UserInfo>) e.data();

            java.util.List<String> displays = new java.util.ArrayList<>();
            for (UserInfo u : users) {
                String status = u.isOnline() ? "온라인" : "오프라인";
                // parseUserId가 첫 토큰을 id로 가져가니까, 맨 앞에 id를 두자!
                displays.add(u.getId() + " (" + status + ")");
            }
            frame.setAllUsers(displays);
            return;
        }





    }
}
