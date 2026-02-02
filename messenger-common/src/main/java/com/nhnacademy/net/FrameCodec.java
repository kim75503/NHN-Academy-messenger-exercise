package com.nhnacademy.net;

import java.io.*;
import java.nio.charset.StandardCharsets;

public final class FrameCodec {
    private FrameCodec() {}

    public static void writeFrame(OutputStream out, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        String header = "message-length: " + body.length + "\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }

    public static String readFrame(InputStream in) throws IOException {
        // 1) prefix 라인 읽기 (끝은 '\n')
        String line = readLineAscii(in);
        if (line == null) return null;

        final String prefix = "message-length:";
        if (!line.startsWith(prefix)) {
            throw new IOException("Invalid frame header: " + line);
        }

        String lenStr = line.substring(prefix.length()).trim();
        int len;
        try {
            len = Integer.parseInt(lenStr);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid length: " + lenStr);
        }

        if (len < 0 || len > 10_000_000) { // 안전 제한(원하면 줄여도 됨)
            throw new IOException("Length out of range: " + len);
        }

        // 2) 본문 len 바이트 정확히 읽기
        byte[] body = readFully(in, len);
        return new String(body, StandardCharsets.UTF_8);
    }

    private static String readLineAscii(InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            // CRLF도 허용하고 싶으면 '\r' 무시 처리 가능
            buf.write(b);
            if (buf.size() > 4096) {
                throw new IOException("Header line too long");
            }
        }
        if (b == -1 && buf.size() == 0) return null;
        return buf.toString(StandardCharsets.UTF_8);
    }

    private static byte[] readFully(InputStream in, int len) throws IOException {
        byte[] data = new byte[len];
        int off = 0;
        while (off < len) {
            int r = in.read(data, off, len - off);
            if (r == -1) throw new EOFException("Unexpected EOF while reading body");
            off += r;
        }
        return data;
    }
}

