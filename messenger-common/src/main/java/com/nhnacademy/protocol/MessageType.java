package com.nhnacademy.protocol;

public enum MessageType {
    LOGIN,
    LOGOUT,
    USER_LIST,

    CHAT_ROOM_CREATE,
    CHAT_ROOM_LIST,
    CHAT_ROOM_ENTER,
    CHAT_ROOM_EXIT,

    CHAT_MESSAGE,
    PRIVATE_MESSAGE,
    CHAT_MESSAGE_HISTORY,

    PUSH_NEW_MESSAGE,
    PUSH_ROOM_ENTER,
    PUSH_ROOM_EXIT,

    ERROR
}
