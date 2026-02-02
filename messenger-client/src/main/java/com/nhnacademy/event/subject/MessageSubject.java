package com.nhnacademy.event.subject;

import com.nhnacademy.Message;
import com.nhnacademy.event.observer.Observer;

import java.util.*;

public class MessageSubject implements Subject{
        private final Map<EventType,List<Observer>> observers = new EnumMap<>(EventType.class);
        public MessageSubject() {
            for (EventType type : EventType.values()) {
                observers.put(type, new ArrayList<>());
            }
        }
        @Override
        public void register(EventType type, Observer observer) {
            observers.get(type).add(observer);
        }
        @Override
        public void unregister(EventType type, Observer observer) {
            observers.get(type).remove(observer);
        }
        @Override
        public void notifyObservers(EventType type, Message<?> message) {
            for (Observer observer : observers.get(type)) {
                observer.update(message);
            }
        }

}
