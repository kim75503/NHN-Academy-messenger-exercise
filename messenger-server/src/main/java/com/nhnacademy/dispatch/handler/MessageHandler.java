package com.nhnacademy.dispatch.handler;

import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.Envelope;

public interface MessageHandler {
    void handle(Envelope<?> request, ClientConnection connection)throws  Exception;
}
