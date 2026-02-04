package com.nhnacademy.net;

import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.codec.MessageIO;
import com.nhnacademy.protocol.Envelope;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class TcpClient implements AutoCloseable{
    private final Socket socket;
    private final InputStream in;
    private final OutputStream out;
    private final JsonCodec jsonCodec;

    public TcpClient(String host, int port, JsonCodec jsonCodec) throws IOException{
        this.socket = new Socket(host, port);
        this.in = socket.getInputStream();
        this.out = socket.getOutputStream();
        this.jsonCodec = jsonCodec;
    }

    public void send(Envelope<?> envelope)throws IOException{
        MessageIO.writeEnvelope(out, jsonCodec , envelope);
    }

    public Envelope<?> receive() throws IOException{
        return MessageIO.readEnvelope(in, jsonCodec);
    }

    @Override
    public void close() throws  IOException{
        socket.close();
    }

}
