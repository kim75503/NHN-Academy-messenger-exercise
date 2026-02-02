package com.nhnacademy.main.view;

import com.nhnacademy.main.event.ChatEvent;
import com.nhnacademy.net.ClientConnection;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Getter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ChatView {
    @Getter
    private final Stage stage;
    private final String userId;
    private final ChatEvent chatEvent;
    private final VBox messageList = new VBox(15);

    // [UI 컨테이너] 방 버튼과 DM 유저 버튼이 동적으로 추가될 공간
    private VBox roomButtonContainer;
    private VBox dmListContainer;

    public ChatView(Stage stage, String userId) {
        this.stage = stage;
        this.userId = userId;
        this.chatEvent = new ChatEvent(stage, userId);
    }

    public Parent getLayout() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #313338;");

        // 사이드 바 영역 구성
        VBox groupRooms = createGroupRoomsBar(); // 그룹챗 아이콘 바
        VBox directMessages = createDMListBar(); // 귓속말 리스트 바
        HBox leftSidebars = new HBox(groupRooms, directMessages);
        root.setLeft(leftSidebars);

        // 중앙 채팅 창 구성
        VBox chatContainer = createChatContainer();
        root.setCenter(chatContainer);

        startMessageListener(); // net 리스너 실행
        return root;
    }

    // 방 생성, 입장, 귓말
    private VBox createGroupRoomsBar() {
        VBox sideBarFrame = new VBox(15);
        sideBarFrame.setPrefWidth(70);
        sideBarFrame.setAlignment(Pos.TOP_CENTER);
        sideBarFrame.setStyle("-fx-background-color: #1E1F22; -fx-padding: 10;");

        Button addBtn = createSideButton("+", "#23A559");
        addBtn.setStyle(addBtn.getStyle() + "-fx-font-size: 20px;");
        addBtn.setOnAction(e -> chatEvent.handleCreateRoom());

        Button joinBtn = createSideButton("⤴", "#5865F2");
        addBtn.setStyle(addBtn.getStyle() + "-fx-font-size: 20px;");
        joinBtn.setOnAction(e -> chatEvent.handleJoinRoom());

        Button dmBtn = createSideButton("📩", "#B5BAC1");
        addBtn.setStyle(addBtn.getStyle() + "-fx-font-size: 20px;");
        dmBtn.setOnAction(e -> chatEvent.handlePrivateMessage());

        // 3. 귓말 버튼 밑 작대기 (구분선)
        Separator line = new Separator();
        line.setMaxWidth(40);
        line.setStyle("-fx-background-color: #35363C;");

        // 4. 방 아이콘이 쌓일 컨테이너 초기화
        this.roomButtonContainer = new VBox(15);
        this.roomButtonContainer.setAlignment(Pos.TOP_CENTER);

        // 5. 전체 버튼 바구니 합치기
        sideBarFrame.getChildren().addAll(addBtn, joinBtn, dmBtn, line, this.roomButtonContainer);

        return sideBarFrame;
    }

    // 귓말 주고 받은 리스트
    private VBox createDMListBar() {
        this.dmListContainer = new VBox(10);
        this.dmListContainer.setPrefWidth(200);
        this.dmListContainer.setStyle("-fx-background-color: #2B2D31; -fx-padding: 15;");

        Label title = new Label("다이렉트 메시지");
        title.setStyle("-fx-text-fill: #949BA4; -fx-font-size: 12; -fx-font-weight: bold;");

        this.dmListContainer.getChildren().add(title);
        return this.dmListContainer;
    }

    // 발신자 -> 귓말 ==> 수신자에게 리스트가 쌓이는 구조
    public void addDirectMessageUserButton(String senderId) {
        // 중복 체크: 이미 리스트에 해당 아이디의 버튼이 있는지 검사
        boolean exists = dmListContainer.getChildren().stream()
                .filter(node -> node instanceof Button)
                .map(node -> ((Button) node).getText())
                .anyMatch(text -> text.equals(senderId));

        if (!exists) {
            Button userBtn = new Button(senderId);
            userBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #8E9297; -fx-alignment: center-left; -fx-pref-width: 180; -fx-cursor: hand;");

            // 버튼 클릭 시 대화 상대를 자동으로 세팅하는 등의 확장 가능
            userBtn.setOnAction(e -> System.out.println("[DM] " + senderId + "님과의 대화창 전환 로직 필요"));

            // UI 스레드에서 안전하게 추가
            Platform.runLater(() -> dmListContainer.getChildren().add(userBtn));
        }
    }
    // 채팅 창
    private VBox createChatContainer() {
        VBox container = new VBox();

        // 날짜 구분선 - 실제 날짜 받기
        String formattedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy년 M월 d일"));
        Label dateLabel = new Label(formattedDate);
        dateLabel.setStyle("-fx-text-fill: #949BA4; -fx-font-size: 12; -fx-background-color: #313338; -fx-padding: 0 10;");
        HBox dateBox = new HBox(dateLabel);
        dateBox.setAlignment(Pos.CENTER);
        dateBox.setPadding(new Insets(20, 0, 10, 0));

        // 메시지 리스트 (스크롤 가능 영역)
        messageList.setPadding(new Insets(10, 20, 10, 20));
        ScrollPane scroll = new ScrollPane(messageList);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        // 입력창 영역
        TextField inputField = new TextField();
        inputField.setPromptText("메시지 보내기 . . ");
        inputField.setStyle("-fx-background-color: #383A40; -fx-text-fill: white; -fx-pref-height: 50;");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        // 채팅 전송 버튼
        Button sendBtn = new Button("➡");
        sendBtn.setStyle("-fx-background-color: #383A40; -fx-text-fill: #B5BAC1; -fx-pref-height: 50; -fx-pref-width: 50; -fx-font-size: 18;");

        // 엔터키 또는 버튼 클릭 시 메시지 전송 이벤트 연결
        inputField.setOnAction(e -> chatEvent.handleSendMessage(inputField, messageList));
        sendBtn.setOnAction(e -> chatEvent.handleSendMessage(inputField, messageList));

        HBox inputArea = new HBox(inputField, sendBtn);
        inputArea.setPadding(new Insets(10, 20, 20, 20));

        container.getChildren().addAll(dateBox, scroll, inputArea);
        return container;
    }

    // 버튼 생성
    private Button createSideButton(String text, String color) {
        Button btn = new Button(text);
        btn.setPrefSize(48, 48);
        btn.setStyle("-fx-background-color: #313338; -fx-text-fill: " + color + "; -fx-background-radius: 24; -fx-cursor: hand;");
        // 호버 효과: 마우스를 올리면 색상이 변하고 모양이 살짝 사각형으로 변함
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-background-radius: 15;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #313338; -fx-text-fill: " + color + "; -fx-background-radius: 24;"));
        return btn;
    }

    // 메시지 리스너
    private void startMessageListener() {
        Thread thread = new Thread(() -> {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(
                    ClientConnection.getInstance().getSocket().getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = in.readLine()) != null) {
                    // [확인] 서버가 뭐라고 대답하는지 일단 다 찍어봄
                    System.out.println("[LISTEN RAW] 서버 수신 데이터: " + line);

                    // 헤더 정보나 빈 줄은 스킵
                    if (line.trim().isEmpty() || line.contains("message-length:")) continue;

                    final String rawLine = line.trim();

                    // [중요] 서버가 "서버 응답: {..." 이딴 식으로 보내서 자꾸 파싱 에러 남
                    // 줄 전체에서 { 를 찾아서 그 앞뒤 군더더기 다 잘라버리고 알맹이만 추출함
                    if (rawLine.contains("{")) {
                        String jsonPart = rawLine.substring(rawLine.indexOf("{"));

                        // [확인] 쓰레기 값 잘라낸 JSON이 잘 나오는지 로그 찍기
                        System.out.println("[LISTEN JSON] 알맹이만 추출해서 처리기로 보냄: " + jsonPart);

                        final String fJson = jsonPart;
                        Platform.runLater(() -> handleServerResponse(fJson));
                        continue;
                    }

                    // 기존 레거시 프로토콜(문자열 형태) 처리
                    if (line.contains("\"data\":\"")) {
                        String fullContent = line.split("\"data\":\"")[1].split("\"")[0];
                        // 채팅 창에서 서버가 아이디가 아닌 서버로 되는것을 방지? 바꿈
                        String sender = "Server"; // 보낸이가 서버라고 지정했을때
                        String message = fullContent;

                        // 메시지에서 아이디 추출
                        // 아이디 1이 아이디 2게 메시지를 보내면 서버 아이디로 보내지는 문제가 발생함
                        // 원인  -> if(fullContent.contains(": ")) -> 콜론 뒤에 공백을 둬서
                        // 아이디:메시지 형식이면 -> 공백을 인지 하지 못 했기 때문에 아이디를 추출하여 메시지를 보내지 못 했음.
                        // 그래서 혹여나 보낸이의 ID 양쪽 공백을 지우고, 보낼 메시지의 양쪽 공백을 지움
                        if(fullContent.contains(":")) {
                            String[] parts = fullContent.split(":", 2);
                            sender = parts[0].trim();
                            message = parts[1].trim();
                        }

                        // 보낸 메시지를 서버로부터 회신 받는 것을 방지 하기 위해
                        // 발신자와 아이디가 같거나
                        // 발신자와 서버가 같거나, 메시지 내용이 마지막 메시지와 같으면 패스
                        // 이유: 아이디: 메시지 -> 서버로 전송
                        // 서버에서 다른 아이디로 전송하기 때문에 -> 이 메세지의 아이디는 서버였음
                        // 그리고 서버가 발신자의 메시지를 따라하기 때문에 -> 메시지 내용이 내가 발신자의 메시지와 같다면 패스하는 로직을 추가함
                        if(sender.equals(this.userId) || (sender.equals("Server") && message.equals(chatEvent.getLastSendMessage()))) continue;

                        final String fSender = sender;
                        final String fMessage = message;

                        // [확인] 일반 메시지 렌더링 직전에 데이터 확인 로그
                        System.out.println("[LISTEN LEGACY] 메시지 띄운다: " + fSender + " -> " + fMessage);

                        // 보낸이, 보낸메시지 순
                        Platform.runLater(() -> chatEvent.renderMessage(fSender, fMessage, messageList));
                    }
                }
            } catch (Exception e) {
                System.err.println("[ERROR] 서버와 연결이 끊겼습니다: " + e.getMessage());
            }
        });
        thread.setDaemon(true); // 프로그램 종료 시 함께 종료되도록 설정
        thread.start();
    }

    // Json 응답
    private void handleServerResponse(String json) {
        // [분석] 서버 응답 앞에 붙은 꼬리표 떼고 순수 JSON만 남긴 상태에서 데이터 추출
        String type = extractJsonValue(json, "type");

        // [중요] 만약 type이 비어있다면 일반 채팅 패킷 {"header":null, "data":"..."} 형태임
        if (type.isEmpty() && json.contains("\"data\":\"")) {
            String fullContent = json.split("\"data\":\"")[1].split("\"")[0];
            String sender = "Server";
            String message = fullContent;

            // 아이디 추출 (님 실험 주석: 콜론 뒤 공백 인지 문제 해결 로직)
            if(fullContent.contains(":")) {
                String[] parts = fullContent.split(":", 2);
                sender = parts[0].trim();
                message = parts[1].trim();
            }

            // 중복 방지 로직 (님 실험 데이터 유지)
            if(sender.equals(this.userId) || (sender.equals("Server") && message.equals(chatEvent.getLastSendMessage()))) return;

            final String fSender = sender;
            final String fMessage = message;
            Platform.runLater(() -> chatEvent.renderMessage(fSender, fMessage, messageList));
            return;
        }

        // 2. 에러 응답인 경우
        if (type.equals("ERROR")) {
            String msg = extractJsonValue(json, "message");
            showErrorPopup(msg);
            return;
        }

        // 3. 서버 응답 규격(로그 확인 결과)에 맞춘 UI 처리
        switch (type) {
            // [확인] 로그에 CHAT-ROOM-CREATE라고 찍히므로 케이스 이름 수정
            case "CHAT-ROOM-CREATE":
                String rName = extractJsonValue(json, "roomName");
                String rId = extractJsonValue(json, "roomId");

                // 만약 roomName이 JSON에 없으면 roomId라도 이름으로 씀
                if(rName.isEmpty()) rName = "Room " + rId;

                System.out.println("[DEBUG] 방 아이콘 생성 시도: " + rName);
                final String finalRName = rName;
                final String finalRId = rId;
                Platform.runLater(() -> addRoomButton(finalRName, finalRId));
                break;

            // [확인] 로그에 CHAT-ROOM-ENTER라고 찍히므로 추가
            case "CHAT-ROOM-ENTER":
                String enterRoomId = extractJsonValue(json, "roomId");
                System.out.println("[DEBUG] 방 입장 확인됨: " + enterRoomId);
                // 입장 성공 시 채팅창 한 번 비워주기 (선택사항)
                Platform.runLater(() -> {
                    messageList.getChildren().clear();
                    chatEvent.renderMessage("System", enterRoomId + "번 방에 입장했습니다.", messageList);
                });
                break;

            case "PRIVATE-MESSAGE":
                String privSender = extractJsonValue(json, "senderId");
                String privMsg = extractJsonValue(json, "message");
                // 귓말 받은 사람 아이디 리스트에 추가
                addDirectMessageUserButton(privSender);
                // 채팅창에 귓속말 렌더링
                chatEvent.renderMessage(privSender + " (귓속말)", privMsg, messageList);
                break;

            case "LOGIN-SUCCESS":
                String sid = extractJsonValue(json, "sessionId");
                chatEvent.setSessionId(sid);
                break;
        }
    }
    // 방 생성시 -> 방 아이디 따서 아이콘 생성
    public void addRoomButton(String roomName, String roomId) {
        String initial = roomName.isEmpty() ? "R" : roomName.substring(0, 1).toUpperCase();
        Button newRoomBtn = createSideButton(initial, "#5865F2");

        // 버튼 클릭 시: 해당 방 아이디로 입장하는 이벤트 연결
        newRoomBtn.setOnAction(e -> {
            System.out.println("[MOVE] " + roomId + "번 방으로 이동합니다.");
            // 추후 chatEvent.handleJoinRoomById(roomId) 로 확장 가능
        });

        // 툴팁 설치: 마우스를 올리면 전체 방 이름과 ID가 보임
        Tooltip.install(newRoomBtn, new Tooltip(roomName + " (ID: " + roomId + ")"));

        if (this.roomButtonContainer != null) {
            this.roomButtonContainer.getChildren().add(newRoomBtn);
        }
    }

    // 값 추출
    private String extractJsonValue(String json, String key) {
        try {
            if (!json.contains("\"" + key + "\"")) return "";
            String[] parts = json.split("\"" + key + "\":");
            return parts[1].split("[,}]")[0].replace("\"", "").trim();
        } catch (Exception e) { return ""; }
    }

    // 에러 팝업 창 생성
    private void showErrorPopup(String msg) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("서버 에러");

        VBox layout = new VBox(15);
        layout.setStyle("-fx-background-color: #313338; -fx-padding: 20; -fx-alignment: center;");

        Label codeLabel = new Label("[Error] 서버 응답 에러");
        codeLabel.setStyle("-fx-text-fill: #F23F42; -fx-font-weight: bold;");
        Label msgLabel = new Label(msg);
        msgLabel.setStyle("-fx-text-fill: white;");

        Button close = new Button("확인");
        close.setStyle("-fx-background-color: #4E5058; -fx-text-fill: white;");
        close.setOnAction(e -> popup.close());

        layout.getChildren().addAll(codeLabel, msgLabel, close);
        popup.setScene(new Scene(layout, 300, 150));
        popup.show();
    }
}