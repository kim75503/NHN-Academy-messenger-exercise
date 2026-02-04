package com.nhnacademy.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.net.TcpClient;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.EnvelopeMapper;
import com.nhnacademy.protocol.ErrorData;
import com.nhnacademy.protocol.MessageType;

import java.io.IOException;

public class ApiClient {
    private final TcpClient client;
    private final EnvelopeMapper mapper;
    private final ObjectMapper om;

    public ApiClient(TcpClient client, EnvelopeMapper mapper, ObjectMapper om){
        this.client = client;
        this.mapper = mapper;
        this.om = om;
    }

    public Envelope<?> request(Envelope<?> req) throws IOException{
        client.send(req);
        Envelope<?> resp = client.receive();
        if(resp.getHeader() != null && resp.getHeader().getType() == MessageType.ERROR){
            ErrorData e = om.convertValue(resp.getData(), ErrorData.class);
            throw new ResponseException(e.getCode(), e.getMessage());
        }
        return resp;
    }

    public <T> T requestAndParse(Envelope<?> req, MessageType expectedType, Class<T> Clazz) throws IOException {
        Envelope<?> resp = request(req);

        if(!Boolean.TRUE.equals(resp.getHeader().getSuccess()))
            throw new RuntimeException("시도 실패");

        if(resp.getHeader().getType() != expectedType)
            throw new RuntimeException("예상치못한 타입: " + resp.getHeader().getType());

        return mapper.toSuccessResponseData(expectedType, resp);
    }

    public <T> T convertData(Object data, Class<T> clazz){
        return om.convertValue(data, clazz);
    }

    public <T> T convertData(Object data, TypeReference<T> ref){
        return om.convertValue(data, ref);
    }
}
