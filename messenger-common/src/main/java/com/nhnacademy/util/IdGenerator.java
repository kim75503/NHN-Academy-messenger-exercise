package com.nhnacademy.util;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private final AtomicLong seq = new AtomicLong(1);

    public long nextId(){
        return seq.getAndIncrement();
    }
}
