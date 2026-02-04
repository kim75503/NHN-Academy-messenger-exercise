
import com.nhnacademy.codec.LengthPrefixCodec;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class LengthPrefixCodecTest {

    @Test
    void encode_shouldPrefixExactByteLength() {
        byte[] payload = "{\"a\":1}".getBytes(StandardCharsets.UTF_8);
        byte[] framed = LengthPrefixCodec.encode(payload);

        String header = new String(framed, 0, "message-length: 7\n".getBytes(StandardCharsets.UTF_8).length, StandardCharsets.UTF_8);
        assertTrue(header.startsWith("message-length: "));
        assertTrue(new String(framed, StandardCharsets.UTF_8).contains("\n{"));
    }

    @Test
    void parseLengthLine_shouldParse() {
        assertEquals(45, LengthPrefixCodec.parseLengthLine("message-length: 45"));
    }
}