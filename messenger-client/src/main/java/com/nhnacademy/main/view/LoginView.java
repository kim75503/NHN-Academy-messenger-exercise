package com.nhnacademy.main.view; // 경로 확인

import com.nhnacademy.main.event.AppEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lombok.Getter;

public class LoginView {
    @Getter
    private final Stage primaryStage; // MainApp으로부터 전달받을 스테이지
    private final AppEvent appEvent; // 동작 처리를 담당할 이벤트 객체

    public LoginView(Stage stage, AppEvent appEvent) {
        this.primaryStage = stage;
        this.appEvent = appEvent;
    }

    public Parent getLayout() {
        // 1. 로그인 레이아웃, 전체 화면 구성 담기
        StackPane stackRoot = new StackPane();
        stackRoot.setStyle("-fx-background-color: #4d3dc4;"); // 연보라 + 파랑

        // 1-1. [배경 레이어] NHN-Link 텍스트 박아 넣기
        VBox bgLayer = new VBox();
        bgLayer.setAlignment(Pos.CENTER);
        bgLayer.setOpacity(0.05); // 색상 연하게
        Label bgText = new Label("NHN-Link");
        bgText.setStyle("-fx-font-size: 220; -fx-font-weight: bold; -fx-text-fill: white;");
        bgLayer.getChildren().add(bgText);

        // 2. 로그인 레이아웃
        VBox loginCard = new VBox(25); // 간격 조금 더 넓히기 20 + 5
        loginCard.setMaxSize(800, 450); // 박스 크기 고정
        loginCard.setAlignment(Pos.CENTER);
        // 디스코드 특유의 어두운 회색과 둥근 모서리
        // padding -> 하단 공백
        loginCard.setStyle("-fx-background-color: #313338; -fx-background-radius: 8; -fx-padding: 40;");

        // 3. 구성 요소
        // 3-1 welcomeText, addictionText 키우기
        VBox headerGroup = new VBox(8);
        headerGroup.setAlignment(Pos.CENTER);// 좌측 배치를 위해 왼쪽 정렬
        headerGroup.setPadding(new Insets(0,0,10,0));
        Label welcomeText = new Label("Welcome back!");
        Label addictionText = new Label("We're so excited to see you again!");
        // 메인 제목: 사이즈(크게), 색상(흰색)
        welcomeText.setStyle("-fx-text-fill: white; -fx-font-size: 28; -fx-font-weight: bold;");
        // 서브 문구: 조금 작고 연한 회색
        addictionText.setStyle("-fx-text-fill: #B5BAC1; -fx-font-size: 18; -fx-font-weight: normal;");
        // 헤더 그룹 그룹화
        headerGroup.getChildren().addAll(welcomeText, addictionText);

        // 아이디/비번
        VBox fieldGroup = new VBox(8); // 간격 5 -> 8로 픽스
        fieldGroup.setAlignment(Pos.CENTER_LEFT);
        // 아이디 입력 칸
        TextField idField = new TextField();
        idField.setPromptText("Id");
        idField.setPrefWidth(350); // 가로 폭 넓히기
        idField.setStyle("-fx-background-color: #1E1F22; -fx-font-size:15;  -fx-text-fill: white; -fx-background-radius: 3; -fx-pref-height: 40;");
        // 비밀번호 입력 칸
        PasswordField pwField = new PasswordField();
        pwField.setPromptText("Password");
        pwField.setPrefWidth(350); // 가로 폭 넓히기
        pwField.setStyle("-fx-background-color: #1E1F22; -fx-font-size: 15; -fx-text-fill: white; -fx-background-radius: 3; -fx-pref-height: 40;");
        // 필드 그룹
        fieldGroup.getChildren().addAll(idField, pwField);
        // 엔터 입력 시 로그인 아이디 필드
        idField.setOnAction(e -> appEvent.handleLogin(idField, pwField));
        // 엔터 입력 시 로그인 비번 필드
        pwField.setOnAction(e -> appEvent.handleLogin(idField, pwField));
        // 로그인 버튼
        Button loginBtn = new Button("Log In");
        loginBtn.setPrefWidth(350);
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: #5865F2; -fx-text-fill: white; -fx-font-size: 20; " +
                "-fx-font-weight: bold; -fx-background-radius: 3; -fx-pref-height: 50; -fx-cursor: hand;");

        // 좌, 우 로그인 박스 생성 (HBox 분할 구현)
        HBox splitContent = new HBox(60); // 왼쪽 폼과 오른쪽 로고 사이 간격 60px
        splitContent.setAlignment(Pos.CENTER);

        // [좌측 영역] 입력 폼 뭉치
        VBox leftForm = new VBox(10);
        leftForm.getChildren().addAll(headerGroup, fieldGroup, loginBtn);

        // [우측 영역] NHN 브랜딩
        VBox rightBranding = new VBox(10);
        rightBranding.setAlignment(Pos.CENTER);
        // 브랜딩 로고 위치 조정
        rightBranding.setPadding(new Insets(0,0,20,20));
        Label bigNHN = new Label("NHN");
        bigNHN.setStyle("-fx-text-fill: white; -fx-font-size: 80; -fx-font-weight: bold;");
        Label logoDesc = new Label("NHN-Link로 로그인");
        logoDesc.setStyle("-fx-text-fill: white; -fx-font-size: 20; -fx-font-weight: bold;");
        rightBranding.getChildren().addAll(bigNHN, logoDesc);

        // 좌우 분단
        splitContent.getChildren().addAll(leftForm, rightBranding);

        // 실행할것들 담기 (최종 레이아웃 조립)
        loginCard.getChildren().add(splitContent);

        // 4-1. 스택에 쌓기 배경 먼저 추가 -> 로그인 카드
        stackRoot.getChildren().addAll(bgLayer, loginCard);

        // 5. 로그인 버튼에 CSS 추가
        loginBtn.setOnMousePressed(e -> loginBtn.setTranslateY(2.0)); // 2px 눌림
        loginBtn.setOnMouseReleased(e -> loginBtn.setTranslateY(0.0)); // 다시 올라옴

        // 로그인 이벤트 호출
        loginBtn.setOnAction(e -> appEvent.handleLogin(idField, pwField));
        return stackRoot; // 최종 레이아웃 반환
    }

}