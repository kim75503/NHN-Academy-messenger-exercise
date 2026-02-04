package com.nhnacademy.protocol;

import com.nhnacademy.DTO.request.*;
import com.nhnacademy.DTO.response.*;

import java.util.EnumMap;
import java.util.Map;

public final class MessageTypeMapping {

    private static final Map<MessageType, Class<?>> REQUEST = new EnumMap<>(MessageType.class);
    private static final Map<MessageType, Class<?>> RESPONSE = new EnumMap<>(MessageType.class);

    static {
        // ===== Requests =====
        REQUEST.put(MessageType.LOGIN, LoginRequest.class);
        REQUEST.put(MessageType.LOGOUT, LogoutRequest.class);

        // USER_LIST는 data가 빈 객체라면 Request 매핑 생략 가능 (data:{} or 없음)
        // REQUEST.put(MessageType.USER_LIST, Void.class);

        REQUEST.put(MessageType.CHAT_ROOM_CREATE, ChatRoomCreateRequest.class);
        REQUEST.put(MessageType.CHAT_ROOM_ENTER, ChatRoomEnterRequest.class);
        REQUEST.put(MessageType.CHAT_ROOM_EXIT, ChatRoomExitRequest.class);

        REQUEST.put(MessageType.CHAT_MESSAGE, ChatMessageRequest.class);
        REQUEST.put(MessageType.PRIVATE_MESSAGE, PrivateMessageRequest.class);
        REQUEST.put(MessageType.CHAT_MESSAGE_HISTORY, ChatMessageHistoryRequest.class);

        // ===== Responses (SUCCESS data) =====
        RESPONSE.put(MessageType.LOGIN, LoginSuccessData.class);
        RESPONSE.put(MessageType.LOGOUT, LogoutSuccessData.class);

        RESPONSE.put(MessageType.CHAT_ROOM_CREATE, ChatRoomCreateSuccessData.class);
        RESPONSE.put(MessageType.CHAT_ROOM_LIST, ChatRoomListSuccessData.class);
        RESPONSE.put(MessageType.CHAT_ROOM_ENTER, ChatRoomEnterSuccessData.class);
        RESPONSE.put(MessageType.CHAT_ROOM_EXIT, ChatRoomExitSuccessData.class);

        RESPONSE.put(MessageType.CHAT_MESSAGE, ChatMessageSuccessData.class);
        RESPONSE.put(MessageType.PRIVATE_MESSAGE, PrivateMessageSuccessData.class);
        RESPONSE.put(MessageType.CHAT_MESSAGE_HISTORY, ChatMessageHistorySuccessData.class);

        // USER_LIST 성공 응답은 List<UserInfo>라서 여기 Response 매핑에 넣기 애매함
        // -> EnvelopeMapper에서 별도 메서드로 처리 추천 (아래에서 제공)
    }

    private MessageTypeMapping() {}

    public static Class<?> requestClass(MessageType type) {
        return REQUEST.get(type);
    }

    public static Class<?> responseClass(MessageType type) {
        return RESPONSE.get(type);
    }
}
