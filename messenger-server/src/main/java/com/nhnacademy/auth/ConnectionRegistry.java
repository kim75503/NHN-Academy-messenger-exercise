package com.nhnacademy.auth;

import com.nhnacademy.net.ClientConnection;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionRegistry {
    private  final Map<String, ClientConnection> online = new ConcurrentHashMap<>();

    public void register(String userId, ClientConnection conn){
        if(userId != null && conn != null) online.put(userId, conn);
    }

    public void unregister(String userId){
        if(userId != null) online.remove(userId);
    }

    public ClientConnection get(String userId){
        return online.get(userId);
    }

    public Collection<ClientConnection> all(){
        return online.values();
    }
}
