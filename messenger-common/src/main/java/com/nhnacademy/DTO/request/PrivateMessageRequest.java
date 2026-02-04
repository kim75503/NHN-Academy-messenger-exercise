package com.nhnacademy.DTO.request;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PrivateMessageRequest {
    private String senderId;
    private String receiverId;
    private String message;

    public PrivateMessageRequest(){}
    public PrivateMessageRequest(String senderId , String receiverId, String message){
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
    }
}
