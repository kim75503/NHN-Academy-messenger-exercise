package com.nhnacademy.command;

import com.nhnacademy.core.ClientContext;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class CommandExecutor {
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public void submit(ClientContext ctx, Command cmd, String[] args,
                       Consumer<CommandResult> callbackOnUiThread) {

        io.submit(() -> {
            try {
                CommandResult r = cmd.execute(ctx, args);
                callbackOnUiThread.accept(r);
            } catch (Exception e) {
                callbackOnUiThread.accept(new CommandResult.Error("CLIENT.EXCEPTION", e.getMessage()));
            }
        });
    }
}

