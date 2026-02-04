package com.nhnacademy.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Envelope <T>{
    private Header header;
    private T data;

    public Envelope() {}

    public Envelope(Header header, T data){
        this.header = header;
        this.data = data;
    }

    public void setHeader(Header header){ this.header = header;}
    public void setData(T data){ this.data = data;}
}
