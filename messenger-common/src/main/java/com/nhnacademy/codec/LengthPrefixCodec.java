package com.nhnacademy.codec;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LengthPrefixCodec {
    private static final Pattern PATTERN = Pattern.compile("^message-length:\\s*(\\d+)$");

    private LengthPrefixCodec(){}

    public static byte[] encode(byte[] payloadBytes){
        String headerLine = "message-length: " + payloadBytes.length + "\n";
        byte[] headerBytes = headerLine.getBytes(StandardCharsets.UTF_8);

        byte[] out = new byte[headerBytes.length + payloadBytes.length];
        System.arraycopy(headerBytes, 0, out, 0, headerBytes.length);
        System.arraycopy(payloadBytes, 0, out, headerBytes.length, payloadBytes.length);
        return out;
    }

    public static int parseLengthLine(String line){
        Matcher m = PATTERN.matcher(line);
        if(!m.matches()){
            throw new IllegalArgumentException("Invalid length prefix: " + line);
        }
        long len = Long.parseLong(m.group(1));
        if(len < 0 || len > Integer.MAX_VALUE){
            throw new IllegalArgumentException("Invalid payload length: "+ len);
        }
        return (int) len;
    }
}
