package com.nhnacademy.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.Message;
import com.nhnacademy.DTO.LoginRequest;

import java.net.Socket;
import java.io.*;

public class ClientTest {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 8080);

        BufferedWriter out = new BufferedWriter(
                new OutputStreamWriter(socket.getOutputStream()));
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        ObjectMapper mapper = new ObjectMapper();

        Message.Header header = new Message.Header(
                "LOGIN",
                java.time.Instant.now().toString(),
                null,
                true
        );

        Message<LoginRequest> req =
                new Message<>(header, new LoginRequest("marco", "nhnacademy123"));

        out.write(mapper.writeValueAsString(req));
        out.newLine();
        out.flush();

        System.out.println("Response: " + in.readLine());
    }
}
