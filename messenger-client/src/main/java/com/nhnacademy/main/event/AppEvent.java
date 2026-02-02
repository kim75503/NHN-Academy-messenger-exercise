package com.nhnacademy.main.event;

import com.nhnacademy.main.view.ChatView;
import com.nhnacademy.net.ClientConnection; // 소켓 관리 클래스
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

public class AppEvent {
    private final Stage stage;

    public AppEvent(Stage stage) {
        this.stage = stage;
    }

    public void handleLogin(TextField idField, TextField pwField) {
        String id = idField.getText().trim();

        if (!id.isEmpty()) {
            try {
                // 서버 포트에 맞춤
                // 포트 번호는 서버 설정(예: 12345)에 맞게 입력하세요.
                ClientConnection.getInstance().connect("localhost", 12345);

                // 2. 서버에 아이디 통신 시도
                // 서버가 "login [ID]" 형식을 원한다면 아래처럼 보냅니다.
                ClientConnection.getInstance().send("login " + id);

                // 3. 통신 성공 하면 채팅 화면으로 전환
                ChatView chatView = new ChatView(stage, id);
                stage.getScene().setRoot(chatView.getLayout());

                System.out.println("[INFO] " + id + "님 서버 연결 및 로그인 완료");

            } catch (IOException e) {
                // NullPointerException 방지
                System.err.println("[ERROR] 서버 연결 실패: " + e.getMessage());
            }
        }
    }
}