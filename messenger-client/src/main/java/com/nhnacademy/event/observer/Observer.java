package com.nhnacademy.event.observer;

import com.nhnacademy.Message;

public interface Observer {
    void update(Message<?> message);
}
