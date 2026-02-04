package com.nhnacademy.dispatch.handler;

import com.nhnacademy.DTO.response.UserInfo;
import com.nhnacademy.auth.UserRepository;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class UserListHandler implements MessageHandler {
    private final UserRepository userRepository;

    public UserListHandler(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    @Override
    public void handle(Envelope<?> request, ClientConnection connection) throws Exception {
        List<UserInfo> list = userRepository.findAll().values().stream()
                .map(u -> new UserInfo(u.getUserId(), u.getName(), u.isOnline()))
                .collect(Collectors.toList());

        Header header = new Header(MessageType.USER_LIST, Instant.now(), null, true);
        connection.send(new Envelope<>(header, list));
    }
}
