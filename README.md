# messenger-exercise-ATGG_03_014-ATGG_03_008

---

**2026-01-29**

<details>
<summary><strong> Maven - 프로젝트 구성 </strong></summary>

## 1) Maven 추천: 멀티모듈로 가는 게 베스트

한 레포 안에 모듈 3~4개로 나누면 **공유 코드(protocol, DTO, 에러코드)**를 깔끔하게 같이 씀.

* messenger/
* pom.xml (parent)
* messenger-common/         # 프로토콜/DTO/유틸 (공유)
* messenger-server/         # 서버
* messenger-client-console/ # 콘솔 클라
* messenger-client-gui/     # GUI 클라(JavaFX or Swing)
* auth-server/              # 인증 

## 2) 공통 모듈 messenger-common 패키지/클래스

- 서버/클라 모두가 알아야 하는 것

**패키지**

* com.nhnacademy.messenger.common.protocol
* com.nhnacademy.messenger.common.dto
* com.nhnacademy.messenger.common.error
* com.nhnacademy.messenger.common.util

### 핵심 클래스들

**protocol**

- MessageType (enum)
  - LOGIN, LOGOUT, LIST_USERS, LIST_ROOMS, CREATE_ROOM, JOIN_ROOM, CHAT, WHISPER, SYSTEM, ERROR
- Envelope
  - MessageType type
  - String requestId
  - Object payload (혹은 제네릭 Envelope<T>)

**dto**

- LoginRequest { username, password? }
- LoginResponse { success, userId, message }
- UserDto { userId, username, status }
- RoomDto { roomId, name, memberCount }
- CreateRoomRequest { roomName }
- JoinRoomRequest { roomId }
- ChatRequest { roomId, text }
- WhisperRequest { toUserId(or username), text }
- ErrorResponse { code, message }

**error**

- ErrorCode (enum)
  - INVALID_REQUEST, AUTH_FAILED, USER_NOT_FOUND, ROOM_NOT_FOUND, NOT_IN_ROOM, DUPLICATE_NAME ...

**util**

- JsonCodec (Jackson/Gson 중 택1)
  - encode(Envelope), decode(String)
- IdGenerator (requestId/roomId 용)


## 3) 서버 messenger-server 패키지/클래스

- 서버는 “연결 관리 + 라우팅 + 상태(유저/방)”가 핵심

**패키지**

* com.nhnacademy.messenger.server
* com.nhnacademy.messenger.server.net
* com.nhnacademy.messenger.server.handler
* com.nhnacademy.messenger.server.service
* com.nhnacademy.messenger.server.store
* com.nhnacademy.messenger.server.model

### 클래스 구조

**net**

- ServerMain : main()
- TcpServer : ServerSocket accept loop
- ClientSession : 한 클라이언트 연결(소켓, in/out, userId, currentRoomId)
- SessionManager : 접속 세션 Map 관리

**handler**

- MessageRouter : MessageType → handler 매핑
- MessageHandler (interface) : handle(ClientSession, Envelope)

구현체들:
- LoginHandler
- LogoutHandler
- UserListHandler
- RoomListHandler
- CreateRoomHandler
- JoinRoomHandler
- ChatHandler
- WhisperHandler

**service (비즈니스 로직)**

* AuthService : 로그인 검증(일단 username 중복 체크만 해도 됨)
* UserService : 유저 목록/상태
* RoomService : 방 생성/입장/목록
* MessagingService : 브로드캐스트/귓속말 전송

**store (상태 저장소: 메모리)**
* UserStore : Map<userId, User>
* RoomStore : Map<roomId, Room>
* MembershipStore : roomId -> Set<userId> 또는 Room 안에 포함

**model**
* User { userId, username, status }
* Room { roomId, name, members(Set) }


## 4) 콘솔 클라 messenger-client-console 패키지/클래스

- 콘솔 클라는 “UI(입력) + 네트워크 + 상태” 분리만 해도 성공함.

**패키지**

* com.nhnacademy.messenger.client.console
* com.nhnacademy.messenger.client.console.ui
* com.nhnacademy.messenger.client.core (※ GUI도 같이 쓰고 싶으면 core를 common처럼 사용 가능)
* com.nhnacademy.messenger.client.net

### 클래스구조

**net**

* ClientConnection : 서버 연결, send, receive loop
* InboundDispatcher : 서버에서 오는 메시지 처리(채팅 수신, 시스템 메시지 등)

**core**

* ClientState : userId, username, currentRoomId, usersCache, roomsCache
* ClientApi : 서버에 요청 보내는 메서드 모음
* login(), logout(), listUsers(), createRoom(), joinRoom(), sendChat(), sendWhisper()

**ui**

* ConsoleApp : main(), 전체 흐름 시작
* ConsoleMenu : 메뉴 렌더/입력 파싱
* CommandParser : /join 1, /w user hi 같은 명령 지원하면 여기서


## 5) GUI 클라 messenger-client-gui 패키지/클래스 

**패키지(JavaFX)**

* com.nhnacademy.messenger.client.gui
* com.nhnacademy.messenger.client.gui.controller
* com.nhnacademy.messenger.client.gui.view
* com.nhnacademy.messenger.client.gui.viewmodel
* com.nhnacademy.messenger.client.net / client.core는 콘솔과 공유 가능


## 6) 기능별로 “어느 클래스에서 처리하는지” 매핑

**로그인/로그아웃**

* Server: LoginHandler→AuthService→UserStore
* Client: ClientApi.login/logout, UI에서 호출

**사용자목록**

* Server: UserListHandler→UserService.list()

**채팅방 생성/입장/목록**

* Server: RoomService + RoomStore + handlers 3개

**채팅 메시지 전송**

* Server: ChatHandler→MessagingService.broadcast(roomId)

**귓속말 전송**

* Server: WhisperHandler→MessagingService.unicast(toUserId)


</details>

<details>
<summary><strong> 로그인  </strong></summary>

test

</details>

<details>
<summary><strong> Console 기반 Client 구현 </strong></summary>

test

</details>

<details>
<summary><strong> GUI 기반 Client 구현(Swing or Java Fx) </strong></summary>

test

</details>

<details>
<summary><strong> 로그아웃 </strong></summary>

test

</details>

<details>
<summary><strong> 사용자목록 </strong></summary>

test

</details>


<details>
<summary><strong> 채팅방 생성/입장 </strong></summary>

test

</details>



<details>
<summary><strong> 채팅방 목록/조회 </strong></summary>

test

</details>



<details>
<summary><strong> 채팅 메시지 전송 </strong></summary>

test

</details>


<details>
<summary><strong> 귓속말 전송 </strong></summary>

test

</details>