새 타입 추가할 때 실수 방지용:

MessageType 추가

Request DTO 생성 + 기본 생성자(빈 생성자) 있음

Success DTO 생성 + 기본 생성자 있음

MessageTypeMapping REQUEST/RESPONSE 둘 다 등록

서버 핸들러 등록 + 인증(sessionId) 검증

클라이언트 요청 코드 + 성공/실패 분기 처리

통합 테스트: 정상/실패(세션 없음, roomId 없음 등)