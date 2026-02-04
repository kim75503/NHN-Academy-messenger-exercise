package com.nhnacademy.protocol;

import java.time.Instant;

public class ErrorEnvelopeFactory {
    private ErrorEnvelopeFactory(){}

    public static Envelope<ErrorData> of(ErrorCode code, String message){
        Header header = new Header(MessageType.ERROR, Instant.now(), null, false);
        return new Envelope<>(header, new ErrorData(code, message));
    }
}
