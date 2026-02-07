package com.nhnacademy.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.codec.JsonCodec;
import com.nhnacademy.event.EventBus;
import com.nhnacademy.net.TcpClient;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.EnvelopeMapper;
import com.nhnacademy.state.ClientSession;

import java.util.concurrent.BlockingQueue;

public class ClientContext {
    private final TcpClient client;
    private final JsonCodec jsonCodec;
    private final ObjectMapper objectMapper;
    private final EnvelopeMapper envelopeMapper;
    private final ClientSession session;
    private final ApiClient api;
    private final BlockingQueue<Envelope<?>> responseQueue;
    private final EventBus eventBus;

    public ClientContext(TcpClient client,
                         JsonCodec jsonCodec,
                         ObjectMapper objectMapper,
                         EnvelopeMapper envelopeMapper,
                         ClientSession session,
                         BlockingQueue<Envelope<?>> responseQueue,
                         EventBus eventBus){
        this.client = client;
        this.jsonCodec = jsonCodec;
        this.objectMapper = objectMapper;
        this.envelopeMapper = envelopeMapper;
        this.session = session;
        this.responseQueue = responseQueue;
        this.api = new ApiClient(client, envelopeMapper, objectMapper, responseQueue);
        this.eventBus = eventBus;
    }

    public TcpClient client(){ return client;}
    public EnvelopeMapper mapper(){return envelopeMapper;}
    public ObjectMapper om(){return objectMapper;}
    public ClientSession session(){ return session;}
    public ApiClient api(){return api;}
    public EventBus eventBus() { return eventBus; }

}


