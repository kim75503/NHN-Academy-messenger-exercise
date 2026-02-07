package com.nhnacademy.command;

public sealed interface CommandResult
        permits CommandResult.Ok, CommandResult.Error, CommandResult.NeedInput {

    record Ok(String message, Object payload) implements CommandResult {}
    record Error(String code, String message) implements CommandResult {}

    // args가 부족하면 GUI/CLI가 추가 입력 UI를 열 수 있게
    record NeedInput(String prompt, String[] requiredKeys) implements CommandResult {}
}
