package com.nhnacademy.main.event;

import com.nhnacademy.net.ClientConnection;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Getter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ChatEvent {
    @Getter private final Stage stage;
    private final String userId;
    @Getter private String lastSendMessage = "";
    @Getter private String sessionId = "";

    public ChatEvent(Stage stage, String userId) {
        this.stage = stage;
        this.userId = userId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
        System.out.println("[DEBUG] ChatEvent 세션 저장 완료: " + this.sessionId);
    }

    // [로직] 메시지 전송 처리
    public void handleSendMessage(TextField inputField, VBox messageList) {
        String message = inputField.getText().trim();
        if (!message.isEmpty()) {
            try {
                // 메시지 전송
                // [분석] 아이디:메시지 형식이면 -> 공백을 인지 하지 못 했기 때문에 아이디를 추출하여 메시지를 보내지 못 했음.
                // 그래서 혹여나 보낸이의 ID 양쪽 공백을 지우고, 보낼 메시지의 양쪽 공백을 지움
                String protocolMessage = this.userId + ": " + message;
                this.lastSendMessage = message;
                ClientConnection.getInstance().send(protocolMessage);

                // 명령어가 아닐 경우만 화면에 출력
                if (!message.startsWith("/")) {
                    renderMessage(userId, message, messageList);
                }
                inputField.clear();
            } catch (Exception e) {
                System.err.println("[ERROR] 전송 실패: " + e.getMessage());
            }
        }
    }

    // [함수: 추가] 방 아이콘 클릭 시 ID를 이용해 즉시 입장하는 로직
    public void handleJoinRoomById(String roomId) {
        if (roomId != null && !roomId.isEmpty()) {
            // API 규격: CHAT-ROOM-ENTER, roomId는 숫자(long)
            sendJsonPacket("CHAT-ROOM-ENTER", String.format("{\"roomId\":%s}", roomId));
        }
    }

    // 메시지 화면 렌더링
    public void renderMessage(String senderId, String text, VBox messageList) {
        // 현재 시간 (예: 오전/오후 10: 30)
        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("a h:mm"));
        // 발신자 Id라벨
        Label idLabel = new Label(senderId);
        idLabel.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 13;");
        // 수산 시간
        Label timeLabel = new Label(currentTime);
        timeLabel.setStyle("-fx-text-fill: #949BA4; -fx-font-size: 10;");
        // 아이디, 시간 배치
        HBox header = new HBox(8, idLabel, timeLabel);
        header.setAlignment(Pos.BOTTOM_LEFT);
        // 메시지 내용 라벨 생성
        Label contentLabel = new Label(text);
        contentLabel.setStyle("-fx-text-fill: #DBDEE1; -fx-font-size: 14;");
        // 줄바꿈 로직
        contentLabel.setWrapText(true);
        // 헤더 + 메시지 내용을 묶은 블록 생성
        VBox messageBlock = new VBox(4, header, contentLabel);
        messageBlock.setPadding(new Insets(8, 0, 8, 0));

        // javaFX에서 화면 업데이트
        Platform.runLater(() -> {
            // 1. 메시지 적재 순서 -> 최근: 하단, 오래됨: 상단 쪽 배치
            messageList.getChildren().add(messageBlock);
            // 2. [자동 스크롤 -> 하단 고정]
            if (messageList.getParent() instanceof ScrollPane scroll) {
                scroll.layout();
                scroll.setVvalue(1.0);
            }
        });
    }

    // [로직] 공통 JSON 패킷 생성 및 서버 전송 (sessionId 포함)
    private void sendJsonPacket(String type, String data) {
        // json 전송 시점 시간 생성
        String timestamp = java.time.OffsetDateTime.now().toString();

        // API 문서 규격: header에 type, timestamp, sessionId 포함
        // 세션 아이디 생성(지역 변수)
        String payload = String.format(
                "{\"header\":{\"type\":\"%s\",\"timestamp\":\"%s\",\"sessionId\":\"%s\"},\"data\":%s}",
                type, timestamp, this.sessionId, data
        );


        try {
            // 바이트 계산
            byte[] payloadBytes = payload.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            String lengthHeader = "message-length: " + payloadBytes.length;

            // 2. 서버가 readLine()으로 읽을 수 있도록 각 줄 끝에 확실히 \n 추가
            String finalData = lengthHeader + "\n" + payload + "\n";

            ClientConnection.getInstance().sendRaw(finalData);
            System.out.println("[DEBUG] 전송(순수 JSON): " + finalData);
        } catch (Exception e) {
            System.err.println("[ERROR] 패킷 전송 실패: " + e.getMessage());
        }
    }

    // javafx 팝업 stage 와 dialog의 차이점
    // dialog -> javafx에서 만들어진 팝업 -> 편의성 좋음
    // stage -> 내가 직접 만드는 팝업 -> 알아서 배치

    // [공통 팝업 스타일] 버튼 박스 생성 로직
    private HBox createCustomButtonBox(Button confirmBtn, Button cancelBtn) {
        HBox box = new HBox(15);
        box.setAlignment(Pos.CENTER);
        confirmBtn.setStyle("-fx-background-color: #23A559; -fx-text-fill: white; -fx-pref-width: 80; -fx-cursor: hand;");
        cancelBtn.setStyle("-fx-background-color: #4E5058; -fx-text-fill: white; -fx-pref-width: 80; -fx-cursor: hand;");
        box.getChildren().addAll(confirmBtn, cancelBtn);
        return box;
    }

    // 1. 방 생성 팝업 stage를 이용해 커스텀
    public void handleCreateRoom() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("방 만들기");

        VBox layout = new VBox(15);
        layout.setStyle("-fx-background-color: #313338; -fx-padding: 25; -fx-alignment: center;");

        Label title = new Label("새 그룹 채팅방 생성");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16;");

        TextField input = new TextField();
        input.setPromptText("방 이름을 입력하세요...");
        input.setStyle("-fx-background-color: #1E1F22; -fx-text-fill: white; -fx-padding: 8;");

        TextField capacityInput = new TextField();
        capacityInput.setPromptText("n(명)");
        capacityInput.setStyle("-fx-background-color: #1E1F22; -fx-text-fill: white; -fx-padding: 8;");

        Button ok = new Button("생성");
        Button cancel = new Button("취소");

        ok.setOnAction(e -> {
            String roomName = input.getText().trim();
            String capacityText = capacityInput.getText().trim();

            if (!roomName.isEmpty()) {
                try {
                    int maxCapacity = capacityText.isEmpty() ? 10 : Integer.parseInt(capacityText);
                    String data = String.format("{\"roomName\":\"%s\", \"maxCapacity\":%d}", roomName, maxCapacity);
                    sendJsonPacket("CHAT-ROOM-CREATE", data);
                    popup.close();
                } catch (NumberFormatException ex) {
                    System.err.println("[ERROR] 인원수는 숫자여야 합니다.");
                }
            }
        });
        cancel.setOnAction(e -> popup.close());

        layout.getChildren().addAll(title, input, capacityInput, createCustomButtonBox(ok, cancel));
        popup.setScene(new Scene(layout, 320, 240));
        popup.show();
    }

    // 2. 방 입장 팝업 (커스텀 Stage 적용)
    public void handleJoinRoom() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("방 입장");

        VBox layout = new VBox(20);
        layout.setStyle("-fx-background-color: #313338; -fx-padding: 25; -fx-alignment: center;");

        Label title = new Label("채팅방 ID 입력");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        TextField input = new TextField();
        input.setPromptText("Room ID를 숫자로 입력하세요...");
        input.setStyle("-fx-background-color: #1E1F22; -fx-text-fill: white;");

        Button ok = new Button("입장");
        Button cancel = new Button("취소");
        ok.setOnAction(e -> {
            String roomId = input.getText().trim();
            if (!roomId.isEmpty()) {
                handleJoinRoomById(roomId); // 통합된 메서드 사용
                popup.close();
            }
        });
        cancel.setOnAction(e -> popup.close());

        layout.getChildren().addAll(title, input, createCustomButtonBox(ok, cancel));
        popup.setScene(new Scene(layout, 320, 180));
        popup.show();
    }

    // 3. 귓속말 팝업 (커스텀 Stage 적용)
    public void handlePrivateMessage() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("귓속말 보내기");

        VBox layout = new VBox(15);
        layout.setStyle("-fx-background-color: #313338; -fx-padding: 20; -fx-alignment: center;");

        Label title = new Label("비밀 메시지 전송");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        TextField targetInput = new TextField();
        targetInput.setPromptText("상대방 ID");
        targetInput.setStyle("-fx-background-color: #1E1F22; -fx-text-fill: white;");

        TextField msgInput = new TextField();
        msgInput.setPromptText("메시지 내용");
        msgInput.setStyle("-fx-background-color: #1E1F22; -fx-text-fill: white;");

        Button ok = new Button("보내기");
        Button cancel = new Button("취소");
        ok.setOnAction(e -> {
            String targetId = targetInput.getText().trim();
            String message = msgInput.getText().trim();
            if (!targetId.isEmpty() && !message.isEmpty()) {
                // API 규격: PRIVATE-MESSAGE, senderId 포함
                String data = String.format("{\"senderId\":\"%s\",\"receiverId\":\"%s\",\"message\":\"%s\"}",
                        this.userId, targetId, message);
                sendJsonPacket("PRIVATE-MESSAGE", data);
                popup.close();
            }
        });
        cancel.setOnAction(e -> popup.close());

        layout.getChildren().addAll(title, targetInput, msgInput, createCustomButtonBox(ok, cancel));
        popup.setScene(new Scene(layout, 350, 220));
        popup.show();
    }
}