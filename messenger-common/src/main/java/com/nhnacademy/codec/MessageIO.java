package com.nhnacademy.codec;

import com.nhnacademy.protocol.Envelope;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class MessageIO {

    private  MessageIO() {}

    public static <T> void writeEnvelope(OutputStream out, JsonCodec jsonCodec, Envelope<T> envelope) throws IOException{
        byte[] paylode = jsonCodec.toJsonBytes(envelope);
        byte[] framed = LengthPrefixCodec.encode(paylode);
        out.write(framed);
        out.flush();
    }

    public static Envelope<?> readEnvelope(InputStream in, JsonCodec jsonCodec) throws IOException{
        String line = readLineUtf8(in);
        if(line == null){
            return null;
        }
        int len = LengthPrefixCodec.parseLengthLine(line);

        byte[] payload = readFully(in, len);
        return jsonCodec.fromJsonBytes(payload, Envelope.class);
    }

    private static String readLineUtf8(InputStream in) throws IOException{
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int b;

        while((b = in.read()) != -1){
            if(b == '\n') break;
            baos.write(b);
        }
        if(b == -1 && baos.size() == 0) return null;
        return baos.toString(StandardCharsets.UTF_8);

    }

    private static byte[] readFully(InputStream in, int len) throws IOException{
        byte[] buf = new byte[len];
        int read = 0;
        while( read < len){
            int r = in.read(buf, read, len - read);
            if(r == -1) throw new EOFException("Unexpected end of stream");
            read += r;
        }
        return  buf;
    }
}
