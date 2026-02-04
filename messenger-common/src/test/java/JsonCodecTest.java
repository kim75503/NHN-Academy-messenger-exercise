

import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class JsonCodecTest {

    @Test
    void envelope_jsonRoundTrip_shouldWork() {
        JsonCodec codec = new JsonCodec(JsonCodec.defaultMapper());

        Envelope<Object> env = new Envelope<>(
                new Header(MessageType.LOGIN, Instant.now(), null, null),
                new Object() { public String userId = "marco"; }
        );

        byte[] bytes = codec.toJsonBytes(env);
        Envelope<?> decoded = codec.fromJsonBytes(bytes, Envelope.class);

        assertNotNull(decoded);
        assertNotNull(decoded.getHeader());
        assertEquals(MessageType.LOGIN, decoded.getHeader().getType());
    }
}
