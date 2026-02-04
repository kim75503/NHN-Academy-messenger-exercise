package com.nhnacademy.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.net.TcpClient;
import com.nhnacademy.protocol.EnvelopeMapper;
import com.nhnacademy.state.ClientSession;

public class ClientContext {
    private final TcpClient client;
    private final JsonCodec jsonCodec;
    private final ObjectMapper objectMapper;
    private final EnvelopeMapper envelopeMapper;
    private final ClientSession session;
    private final ApiClient api;

    public ClientContext(TcpClient client,
                         JsonCodec jsonCodec,
                         ObjectMapper objectMapper,
                         EnvelopeMapper envelopeMapper,
                         ClientSession session){
        this.client = client;
        this.jsonCodec = jsonCodec;
        this.objectMapper = objectMapper;
        this.envelopeMapper = envelopeMapper;
        this.session = session;
        this.api = new ApiClient(client, envelopeMapper, objectMapper);
    }

    public TcpClient client(){ return client;}
    public EnvelopeMapper mapper(){return envelopeMapper;}
    public ObjectMapper om(){return objectMapper;}
    public ClientSession session(){ return session;}
    public ApiClient api(){return api;}
}
