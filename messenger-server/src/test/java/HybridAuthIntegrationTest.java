
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.Message;
import com.nhnacademy.DTO.AuthRequest;
import com.nhnacademy.DTO.MeResponse;
import com.nhnacademy.net.FrameCodec;
import com.nhnacademy.server.net.TcpServer;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class HybridAuthIntegrationTest {

    private static HttpServer fakeAuthServer;
    private static int authPort;
    private static String validToken; // 발급한 토큰(세션)
    private static final ObjectMapper mapper = new ObjectMapper();

    private static Thread tcpThread;
    private static int tcpPort;

    @BeforeAll
    static void startServers() throws Exception {
        // 1) 가짜 auth 서버 시작 (랜덤 포트)
        fakeAuthServer = HttpServer.create(new InetSocketAddress(0), 0);
        authPort = fakeAuthServer.getAddress().getPort();

        validToken = UUID.randomUUID().toString();

        // GET /api/users/me -> Authorization: Bearer {token} 검증
        fakeAuthServer.createContext("/api/users/me", exchange -> {
            String auth = exchange.getRequestHeaders().getFirst("Authorization");
            if (auth != null && auth.equals("Bearer " + validToken)) {
                byte[] body = mapper.writeValueAsBytes(new MeResponse("marco"));
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            } else {
                exchange.sendResponseHeaders(401, -1);
            }
            exchange.close();
        });

        fakeAuthServer.start();

        // 2) TCP 서버 시작 (랜덤 포트)
        tcpPort = findFreePort();

        // ⚠️ 여기서 TcpServer가 AuthApiClient baseUrl을 주입받을 수 있어야 함.
        // 만약 TcpServer 내부에서 auth baseUrl을 하드코딩했다면, 테스트용 생성자 하나 추가하는 걸 추천.
        TcpServer tcpServer = new TcpServer(tcpPort, "http://localhost:" + authPort); // ← 생성자 필요(아래 주석 참고)
        tcpThread = new Thread(() -> {
            try {
                tcpServer.start();
            } catch (Exception ignored) {}
        });
        tcpThread.setDaemon(true);
        tcpThread.start();

        // 서버 뜰 시간 아주 짧게
        Thread.sleep(200);
    }

    @AfterAll
    static void stopServers() {
        if (fakeAuthServer != null) fakeAuthServer.stop(0);
    }

    @Test
    void auth_success_then_receive_auth_success() throws Exception {
        try (Socket s = new Socket("localhost", tcpPort)) {
            // AUTH 요청 전송 (Length-Prefix)
            Message.Header h = new Message.Header("AUTH", "2024-01-09T12:00:00Z", null, true);
            Message<AuthRequest> req = new Message<>(h, new AuthRequest(validToken));
            String json = mapper.writeValueAsString(req);

            FrameCodec.writeFrame(s.getOutputStream(), json);

            // 응답 수신
            String respJson = FrameCodec.readFrame(s.getInputStream());
            assertNotNull(respJson);

            Message<?> base = mapper.readValue(respJson, Message.class);
            assertEquals("AUTH-SUCCESS", base.getHeader().getType());
            assertTrue(base.getHeader().getSuccess());
            assertNotNull(base.getHeader().getSessionId()); // tcp-session-id
        }
    }

    @Test
    void auth_fail_invalid_token_should_error() throws Exception {
        try (Socket s = new Socket("localhost", tcpPort)) {
            String invalid = "invalid-token";

            Message.Header h = new Message.Header("AUTH", "2024-01-09T12:00:00Z", null, true);
            Message<AuthRequest> req = new Message<>(h, new AuthRequest(invalid));
            String json = mapper.writeValueAsString(req);

            FrameCodec.writeFrame(s.getOutputStream(), json);

            String respJson = FrameCodec.readFrame(s.getInputStream());
            Message<?> base = mapper.readValue(respJson, Message.class);
            assertEquals("ERROR", base.getHeader().getType());
        }
    }

    private static int findFreePort() throws IOException {
        try (ServerSocket ss = new ServerSocket(0)) {
            ss.setReuseAddress(true);
            return ss.getLocalPort();
        }
    }
}
