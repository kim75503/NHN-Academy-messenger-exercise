package com.nhnacademy.main;

import com.nhnacademy.main.event.AppEvent;
import com.nhnacademy.main.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        // [수정] LoginEvent 대신 우리가 로직을 넣은 AppEvent를 사용합니다!
        AppEvent appEvent = new AppEvent(primaryStage);

        // [수정] LoginView에도 새로 만든 appEvent를 전달합니다.
        LoginView loginView = new LoginView(primaryStage, appEvent);

        // 첫 화면 설정
        Scene scene = new Scene(loginView.getLayout(), 950, 600);

        primaryStage.setScene(scene);
        primaryStage.setTitle("N-Link");
        primaryStage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}