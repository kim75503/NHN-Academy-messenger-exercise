import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.EnvelopeMapper;
import com.nhnacademy.protocol.Header;
import com.nhnacademy.protocol.MessageType;
import com.nhnacademy.DTO.request.LoginRequest;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class EnvelopeMapperTest {

    @Test
    void toRequestData_shouldConvertLinkedHashMapToDto() {
        JsonCodec jsonCodec = new JsonCodec(JsonCodec.defaultMapper());
        EnvelopeMapper mapper = new EnvelopeMapper(JsonCodec.defaultMapper());

        Envelope<LoginRequest> req = new Envelope<>(
                new Header(MessageType.LOGIN, Instant.now(), null, null),
                new LoginRequest("marco", "nhnacademy123")
        );

        byte[] bytes = jsonCodec.toJsonBytes(req);
        Envelope<?> decoded = jsonCodec.fromJsonBytes(bytes, Envelope.class);

        LoginRequest converted = mapper.toRequestData(decoded);

        assertNotNull(converted);
        assertEquals("marco", converted.getUserId());
        assertEquals("nhnacademy123", converted.getPassword());
    }
}
