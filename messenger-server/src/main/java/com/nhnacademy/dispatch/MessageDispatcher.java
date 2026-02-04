package com.nhnacademy.dispatch;

import com.nhnacademy.auth.SessionManager;
import com.nhnacademy.dispatch.handler.MessageHandler;
import com.nhnacademy.net.ClientConnection;
import com.nhnacademy.protocol.Envelope;
import com.nhnacademy.protocol.ErrorCode;
import com.nhnacademy.protocol.ErrorEnvelopeFactory;
import com.nhnacademy.protocol.MessageType;

public class MessageDispatcher {
    private final SessionManager sessionManager;
    private final HandlerFactory factory;

    public MessageDispatcher(SessionManager sessionManager, HandlerFactory factory){
        this.sessionManager = sessionManager;
        this.factory = factory;
    }

    public void dispatch(Envelope<?> request, ClientConnection connection) throws Exception{
        if(request == null || request.getHeader() == null || request.getHeader().getType() == null){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.PROTOCOL_MISSING_HEADER, "누락된 헤더/타입"));
            return;
        }

        MessageType type = request.getHeader().getType();

        if(type != MessageType.LOGIN){
            String sessionId = request.getHeader().getSessionId();
            if(!sessionManager.isValid(sessionId)){
                connection.send(ErrorEnvelopeFactory.of(ErrorCode.AUTH_INVALID_SESSION, "유효하지 않은 세션입니다."));
                return ;
            }
        }

        MessageHandler handler = factory.get(type);
        if(handler == null){
            connection.send(ErrorEnvelopeFactory.of(ErrorCode.INTERNAL_SERVER_ERROR,"지원하지 않은 타입: "+ type));
            return;
        }

        handler.handle(request, connection);
    }
}
