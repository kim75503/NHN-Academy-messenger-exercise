package com.nhnacademy.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventBus {
    private final List<ClientEventListener> listeners = new CopyOnWriteArrayList<>();

    public void add(ClientEventListener l) { listeners.add(l); }
    public void remove(ClientEventListener l) { listeners.remove(l); }

    public void publish(ClientEvent e) {
        for (ClientEventListener l : listeners) l.onEvent(e);
    }
}
