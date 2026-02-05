package com.nhnacademy.command;

import java.util.LinkedHashMap;
import java.util.Map;

public class CommandRegistry {
    private final Map<String, Command> map = new LinkedHashMap<>();

    public void register(Command cmd){
        map.put(cmd.name().toLowerCase(), cmd);
    }

    public Command find(String name){
        if(name == null) return null;
        return map.get(name.toLowerCase());
    }

    public String helpText(){
        StringBuilder sb = new StringBuilder();
        for( Command c : map.values()){
            sb.append(String.format("%-15s - %s%n", c.name(), c.help()));
        }
        sb.append(String.format("%-15s - %s%n", "/exit", "프로그램 종료"));
        return sb.toString();
    }

}
