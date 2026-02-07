package com.nhnacademy.command;

import com.nhnacademy.core.ClientContext;
import com.nhnacademy.event.ClientEvent;

public class HelpCommand implements Command {
    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override public String name(){ return "/help"; }
    @Override public String help(){ return "명령어 목록"; }
    @Override public boolean requiresLogin(){ return false; }

    @Override
    public CommandResult execute(ClientContext ctx, String[] args) {
        String text = registry.helpText();
        ctx.eventBus().publish(new ClientEvent.HelpRequested(text));
        return new CommandResult.Ok("도움말 출력", text);
    }
}
