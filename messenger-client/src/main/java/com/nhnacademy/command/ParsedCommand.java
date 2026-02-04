package com.nhnacademy.command;

import java.util.List;

public class ParsedCommand {
    private final String name;
    private final List<String> args;

    public ParsedCommand(String name, List<String> args){
        this.name = name;
        this.args = args;
    }

    public String name() {return name;}
    public List<String> args(){return args;}

    public String arg(int idx){
        return (idx >= 0 && idx < args.size()) ? args.get(idx) : null;
    }
}
