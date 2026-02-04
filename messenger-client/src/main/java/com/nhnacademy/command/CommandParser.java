package com.nhnacademy.command;

import java.util.ArrayList;
import java.util.List;

public class CommandParser {

    public ParsedCommand parse(String line){
        if(line == null) return null;

        String trimmed = line.trim();
        if(trimmed.isEmpty()) return null;

        List<String> tokens = tokenize(trimmed);
        if(tokens.isEmpty()) return null;

        String name = tokens.get(0);
        List<String> args = tokens.subList(1, tokens.size());

        return  new ParsedCommand(name, args);
    }

    private List<String> tokenize(String s){
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for(int i = 0; i < s.length(); i++){
            char c = s.charAt(i);

            if(c == '"'){
                inQuotes = !inQuotes;
                continue;
            }

            if(!inQuotes && Character.isWhitespace(c)){
                if(!cur.isEmpty()){
                    out.add(cur.toString());
                    cur.setLength(0);
                }
            } else {
                cur.append(c);
            }
        }
        if (!cur.isEmpty()) out.add(cur.toString());
        return out;
    }
}
