package com.nhnacademy.protocol;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.DTO.response.UserInfo;

import java.util.List;

public final class EnvelopeMapper {

    private final ObjectMapper mapper;

    public EnvelopeMapper(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * 요청 data를 MessageType 기준으로 DTO로 변환
     */
    @SuppressWarnings("unchecked")
    public <T> T toRequestData(Envelope<?> envelope) {
        if (envelope == null || envelope.getHeader() == null) {
            throw new IllegalArgumentException("Envelope/header is null");
        }
        MessageType type = envelope.getHeader().getType();
        Class<?> clazz = MessageTypeMapping.requestClass(type);
        if (clazz == null) {
            // data가 없거나, 매핑이 아직 없는 타입이면 null 반환/예외 중 선택 가능
            return null;
        }
        Object raw = envelope.getData();
        return (T) mapper.convertValue(raw, clazz);
    }

    /**
     * 성공 응답 data를 MessageType 기준으로 DTO로 변환
     * (응답 header.type이 "CHAT-MESSAGE-SUCCESS" 같은 문자열이면 매핑 방식이 달라져야 하는데,
     *  너희 문서/enum이 SUCCESS를 따로 두지 않으니 "요청 type" 기준으로 매핑한다는 전제로 설계)
     */
    @SuppressWarnings("unchecked")
    public <T> T toSuccessResponseData(MessageType originalRequestType, Envelope<?> envelope) {
        if (envelope == null || envelope.getHeader() == null) {
            throw new IllegalArgumentException("Envelope/header is null");
        }
        Class<?> clazz = MessageTypeMapping.responseClass(originalRequestType);
        if (clazz == null) return null;

        Object raw = envelope.getData();
        return (T) mapper.convertValue(raw, clazz);
    }

    public ErrorData toErrorData(Envelope<?> envelope){
        Object raw = envelope.getData();
        return mapper.convertValue(raw, ErrorData.class);
    }

    /**
     * USER-LIST 성공 응답처럼 data가 List<UserInfo>인 케이스
     */
    public List<UserInfo> toUserInfoList(Envelope<?> envelope) {
        Object raw = envelope.getData();
        return mapper.convertValue(raw, new TypeReference<List<UserInfo>>() {});
    }

}
