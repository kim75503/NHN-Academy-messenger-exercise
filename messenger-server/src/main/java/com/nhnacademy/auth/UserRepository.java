package com.nhnacademy.auth;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {
    private final Map<String, UserRecord> users =new ConcurrentHashMap<>();

    public UserRepository() {
        //임시계정
        users.put("marco", new UserRecord("marco", "1234", "마르코"));
        users.put("kim", new UserRecord("kim", "1234", "김민서"));
        users.put("moon", new UserRecord("moon", "1234", "문재민"));
    }

    public Optional<UserRecord> findById(String userId){
        return Optional.ofNullable(users.get(userId));
    }

    public Map<String, UserRecord> findAll(){return new HashMap<>(users);}
}
