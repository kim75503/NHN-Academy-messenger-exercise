import com.nhnacademy.net.FrameCodec;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class FrameCodecTest {

    @Test
    void writeThenRead_frame_ok() throws Exception {
        String json = "{\"hello\":\"world\",\"korean\":\"안녕\"}";

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        FrameCodec.writeFrame(out, json);

        byte[] bytes = out.toByteArray();
        ByteArrayInputStream in = new ByteArrayInputStream(bytes);

        String decoded = FrameCodec.readFrame(in);

        assertEquals(json, decoded);
    }

    @Test
    void readFrame_invalidHeader_throws() {
        byte[] bad = "len: 10\n{\"a\":1}".getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream in = new ByteArrayInputStream(bad);

        assertThrows(Exception.class, () -> FrameCodec.readFrame(in));
    }
}
