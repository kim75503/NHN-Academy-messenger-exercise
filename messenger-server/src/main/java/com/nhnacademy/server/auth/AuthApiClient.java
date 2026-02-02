package com.nhnacademy.server.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.MeResponse;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AuthApiClient {
    private final String baseUrl;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public AuthApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String verifySessionAndGetUserId(String sessionId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/users/me"))
                    .header("Authorization", "Bearer " + sessionId)
                    .GET()
                    .build();

            HttpResponse<String> res = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // ✅ 디버그 로그 (일단 켜두자)
            System.out.println("[AuthApiClient] status=" + res.statusCode());
            System.out.println("[AuthApiClient] body=" + res.body());

            if (res.statusCode() != 200) {
                return null;
            }

            MeResponse me = mapper.readValue(res.body(), MeResponse.class);
            return me.getUserId();
        } catch (Exception e) {
            e.printStackTrace(); // ✅ 지금은 원인 확인용
            return null;
        }
    }
}
