package com.nhnacademy.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.LoginRequest;
import com.nhnacademy.DTO.LoginResponse;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class LoginApi {
    private final String baseUrl;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public LoginApi(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public LoginResponse login(LoginRequest req) throws Exception {
        String body = mapper.writeValueAsString(req);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/users/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> res = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (res.statusCode() != 200) {
            throw new RuntimeException("HTTP login failed: " + res.statusCode() + " body=" + res.body());
        }

        return mapper.readValue(res.body(), LoginResponse.class);
    }
}

