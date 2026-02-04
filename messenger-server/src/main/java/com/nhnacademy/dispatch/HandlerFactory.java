package com.nhnacademy.dispatch;

import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.auth.UserRepository;
import com.nhnacademy.dispatch.handler.LoginHandler;
import com.nhnacademy.dispatch.handler.LogoutHandler;
import com.nhnacademy.dispatch.handler.MessageHandler;
import com.nhnacademy.dispatch.handler.UserListHandler;
import com.nhnacademy.protocol.MessageType;

import java.util.EnumMap;
import java.util.Map;

public class HandlerFactory {
    private  final Map<MessageType, MessageHandler> handlers = new EnumMap<>(MessageType.class);

    public HandlerFactory(UserRepository userRepository, SessionManager sessionManager){
        handlers.put(MessageType.LOGIN, new LoginHandler(userRepository, sessionManager));
        handlers.put(MessageType.LOGOUT, new LogoutHandler(userRepository, sessionManager));
        handlers.put(MessageType.USER_LIST, new UserListHandler(userRepository));
        //여기 다른 기능 추가 등록
    }

    public MessageHandler get(MessageType type){
        return handlers.get(type);
    }
}