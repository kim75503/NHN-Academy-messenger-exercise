package com.nhnacademy.command;

import com.nhnacademy.core.ClientContext;

import java.util.Scanner;

public interface Command {
    String name();           // "/login", "/users", "/logout"
    String help();           // 도움말
    boolean requiresLogin(); // 로그인 필요 여부

    void execute(ClientContext ctx, Scanner sc, String[] args) throws  Exception;
}
