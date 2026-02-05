package com.nhnacademy.command;

import com.nhnacademy.core.ClientContext;

import java.util.Scanner;


public class HelpCommand implements Command{
    @Override public String name(){ return "/help";}
    @Override public String help(){ return "명령어 목록";}
    @Override public boolean requiresLogin() {return false;}

    CommandRegistry registry = new CommandRegistry();

    @Override
    public void execute(ClientContext ctx, Scanner sc, String[] args) {
        registry.register(new HelpCommand());
        registry.register(new LoginCommand());
        registry.register(new LogoutCommand());
        registry.register(new UserListCommand());
        registry.register(new ChatRoomCreateCommand());
        registry.register(new ChatRoomEnterCommand());
        registry.register(new ChatRoomExitCommand());
        registry.register(new ChatRoomListCommand());
        registry.register(new ChatMessageCommand());
        registry.register(new PrivateMessageCommand());
        registry.register(new ChatHistoryCommand());

        System.out.println("사용 가능한 명령어:");
        System.out.println(registry.helpText());
    }

}
