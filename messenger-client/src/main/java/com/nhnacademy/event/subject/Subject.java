package com.nhnacademy.event.subject;
import com.nhnacademy.Message;
import com.nhnacademy.event.observer.Observer;

public interface Subject {
    void register(EventType type, Observer observer);
    void unregister(EventType type, Observer observer);
    void notifyObservers(EventType type, Message<?> message);
}
