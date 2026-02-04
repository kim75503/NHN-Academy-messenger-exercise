package com.nhnacademy.codec;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.Objects;

public class JsonCodec {

    private final ObjectMapper mapper;

    public JsonCodec(ObjectMapper mapper){
        this.mapper = mapper;

    }

    public static ObjectMapper defaultMapper(){
        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());

        return om;
    }

    public byte[] toJsonBytes(Object obj){
        try{
            return mapper.writeValueAsBytes(obj);
        }catch (JsonProcessingException e){
            throw new IllegalArgumentException("JSON serialization failed", e);
        }
    }

    public <T> T fromJsonBytes(byte[] bytes, Class<T> clazz) {
        try {
            return mapper.readValue(bytes, clazz);
        } catch (Exception e) {
            throw new IllegalArgumentException("JSON desrialization failed", e);
        }
    }
}
