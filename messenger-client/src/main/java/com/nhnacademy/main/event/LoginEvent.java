package com.nhnacademy.main.event;

import com.nhnacademy.main.view.ChatView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginEvent {
    private final Stage primaryStage;
    private final AppEvent appEvent;

    public LoginEvent(Stage stage, AppEvent appEvent) {
        this.primaryStage = stage;
        this.appEvent = appEvent;
    }

    // 로그인 버튼 클릭 시 실행될 핵심 로직
    public void handleLogin(TextField idField) {
        String id = idField.getText();
        if (!id.isEmpty()) {
            // ChatView로 장면 전환
            ChatView chatView = new ChatView(primaryStage, id);
            primaryStage.getScene().setRoot(chatView.getLayout());
            System.out.println("로그인 성공: " + id);
        }
    }
}