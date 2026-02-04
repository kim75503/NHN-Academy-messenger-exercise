package com.nhnacademy.DTO.response;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrivateMessageSuccessData {
    private String senderId;
    private String receiverId;
    private String message;
    private long messageId;

    public PrivateMessageSuccessData(){}

    public PrivateMessageSuccessData(String senderId, String receiverId, String message, long messageId){
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
        this.messageId = messageId;
    }
}
