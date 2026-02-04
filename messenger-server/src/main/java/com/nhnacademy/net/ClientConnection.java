package com.nhnacademy.net;

import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.codec.MessageIO;
import com.nhnacademy.dispatch.MessageDispatcher;
import com.nhnacademy.protocol.Envelope;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class ClientConnection implements Runnable{
    private final Socket socket;
    private final InputStream in;
    private final OutputStream out;

    private final JsonCodec jsonCodec;
    private final MessageDispatcher dispatcher;

    public ClientConnection(Socket socket, JsonCodec jsonCodec, MessageDispatcher dispatcher) throws IOException{
        this.socket = socket;
        this.jsonCodec = jsonCodec;
        this.dispatcher = dispatcher;
        this.in = socket.getInputStream();
        this.out = socket.getOutputStream();
    }

    public void send(Envelope<?> envelope) throws IOException{
        MessageIO.writeEnvelope(out, jsonCodec, envelope);
    }

    public void run(){
        try(socket){
            while(true){
                Envelope<?> env = MessageIO.readEnvelope(in,jsonCodec);
                if(env == null) break;
                dispatcher.dispatch(env, this);
            }
        }catch (Exception e){
            System.out.println("[서버] 연결 중지 : " + e.getMessage());
        }
    }
}
