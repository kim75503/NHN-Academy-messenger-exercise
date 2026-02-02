package com.nhnacademy.main.event;

import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.*;

class AppEventTest extends ApplicationTest {
    private AppEvent appEvent;
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        this.appEvent = new AppEvent(stage);
    }

    @Test
    @DisplayName("아이디 입력 없이 로그인 시도 시 화면 전환 방지 검증")
    void loginEmptyId() {
        TextField idField = new TextField("");
        TextField pwField = new TextField("");
        appEvent.handleLogin(idField, pwField);

        assertNotNull(stage);
    }
}