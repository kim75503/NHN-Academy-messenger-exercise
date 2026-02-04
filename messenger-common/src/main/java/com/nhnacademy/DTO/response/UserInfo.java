package com.nhnacademy.DTO.response;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserInfo {
    private String id;
    private String name;
    private boolean online;

    public UserInfo(){}

    public UserInfo(String id, String name, boolean online){
        this.id= id;
        this.name = name;
        this.online = online;
    }
}
