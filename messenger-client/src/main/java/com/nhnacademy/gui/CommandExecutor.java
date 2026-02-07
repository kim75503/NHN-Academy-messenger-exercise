package com.nhnacademy.gui;

import com.nhnacademy.command.Command;
import com.nhnacademy.command.CommandResult;
import com.nhnacademy.core.ClientContext;

import javax.swing.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class CommandExecutor {
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public void submit(ClientContext ctx, Command cmd, String[] args,
                       Consumer<CommandResult> onUi) {
        io.submit(() -> {
            CommandResult r;
            try {
                r = cmd.execute(ctx, args);
            } catch (Exception e) {
                r = new CommandResult.Error("CLIENT.EXCEPTION", e.getMessage());
            }

            CommandResult finalR = r;
            SwingUtilities.invokeLater(() -> onUi.accept(finalR));
        });
    }

    public void shutdown() {
        io.shutdownNow();
    }
}

