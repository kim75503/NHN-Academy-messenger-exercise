package com.nhnacademy.dispatch;

import com.nhnacademy.auth.ConnectionRegistry;
import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.auth.UserRepository;
import com.nhnacademy.dispatch.handler.*;
import com.nhnacademy.message.MessageStore;
import com.nhnacademy.protocol.MessageType;
import com.nhnacademy.room.RoomManager;
import com.nhnacademy.util.IdGenerator;

import java.util.EnumMap;
import java.util.Map;

public class HandlerFactory {
    private  final Map<MessageType, MessageHandler> handlers = new EnumMap<>(MessageType.class);

    public HandlerFactory(UserRepository userRepository, SessionManager sessionManager, RoomManager roomManager, ConnectionRegistry registry,
                          RoomBroadcaster broadcaster , IdGenerator messageIdGenerator, MessageStore messageStore){
        handlers.put(MessageType.LOGIN, new LoginHandler(userRepository, sessionManager, registry));
        handlers.put(MessageType.LOGOUT, new LogoutHandler(userRepository, sessionManager, registry));
        handlers.put(MessageType.USER_LIST, new UserListHandler(userRepository));
        handlers.put(MessageType.CHAT_ROOM_CREATE, new ChatRoomCreateHandler(roomManager));
        handlers.put(MessageType.CHAT_ROOM_LIST, new ChatRoomListHandler(roomManager));
        handlers.put(MessageType.CHAT_ROOM_ENTER, new ChatRoomEnterHandler(roomManager, sessionManager,broadcaster));
        handlers.put(MessageType.CHAT_ROOM_EXIT, new ChatRoomExitHandler(roomManager, sessionManager,broadcaster));
        handlers.put(MessageType.CHAT_MESSAGE, new ChatMessageHandler(roomManager,sessionManager,registry,messageIdGenerator,messageStore, userRepository));
        handlers.put(MessageType.PRIVATE_MESSAGE, new PrivateMessageHandler(sessionManager,userRepository,registry, messageIdGenerator));
        handlers.put(MessageType.CHAT_MESSAGE_HISTORY, new ChatMessageHistoryHandler(roomManager,messageStore,sessionManager));
        //여기 다른 기능 추가 등록
    }

    public MessageHandler get(MessageType type){
        return handlers.get(type);
    }
}