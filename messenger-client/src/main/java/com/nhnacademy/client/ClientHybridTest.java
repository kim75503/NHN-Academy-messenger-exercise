package com.nhnacademy.client;

public class ClientHybridTest {
    public static void main(String[] args) throws Exception {
        HybridClient client = new HybridClient("http://localhost:8080", "localhost", 9000);

        client.loginAllInOne("marco", "nhnacademy123");

        System.out.println("✅ API Token(sessionId) = " + client.getApiToken());
        System.out.println("✅ TCP SessionId        = " + client.getTcpSessionId());
        System.out.println("✅ UserId               = " + client.getUserId());

        // 여기서부터 USER-LIST, CHAT 등 요청을 tcpSessionId 넣어서 보내면 됨
        client.close();
    }
}
