package com.nhnacademy.event;

import com.nhnacademy.DTO.response.PushRoomEventData;
import com.nhnacademy.protocol.MessageType;

public sealed interface ClientEvent permits ClientEvent.ChatHistoryLoaded, ClientEvent.ChatMessageSent, ClientEvent.HelpRequested, ClientEvent.LoginStateChanged, ClientEvent.PrivateMessageSent, ClientEvent.PushChatMessage, ClientEvent.PushPrivateMessage, ClientEvent.PushRoomEvent, ClientEvent.RoomCreated, ClientEvent.RoomEntered, ClientEvent.RoomExited, ClientEvent.RoomListUpdated, ClientEvent.UserListUpdated {

    record HelpRequested(String helpText) implements ClientEvent {}
    record LoginStateChanged(String userId, String sessionId, boolean loggedIn) implements ClientEvent {}

    record UserListUpdated(Object data) implements ClientEvent {}

    record RoomCreated(Object data) implements ClientEvent {}
    record RoomListUpdated(Object data) implements ClientEvent {}
    record RoomEntered(Object data) implements ClientEvent {}
    record RoomExited(Object data) implements ClientEvent {}

    record ChatMessageSent(Object data) implements ClientEvent {}
    record ChatHistoryLoaded(Object data) implements ClientEvent {}

    record PrivateMessageSent(Object data) implements ClientEvent {}

    // ClientEvent.java에 추가
    record PushRoomEvent(MessageType type, PushRoomEventData data) implements ClientEvent {}
    record PushChatMessage(Object data) implements ClientEvent {}
    record PushPrivateMessage(Object data) implements ClientEvent {}

}