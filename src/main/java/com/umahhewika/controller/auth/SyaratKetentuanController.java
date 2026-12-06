package com.umahhewika.controller.auth;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;

public class SyaratKetentuanController {

    @FXML
    private ScrollPane contentScrollPane;

    @FXML
    private Button tutupButton;

    @FXML
    private Button setujuButton;

    private Runnable onSetujuCallback;

    public void setOnSetujuCallback(Runnable onSetujuCallback) {
        this.onSetujuCallback = onSetujuCallback;
    }

    @FXML
    private void handleSetuju() {
        if (onSetujuCallback != null) {
            onSetujuCallback.run();
        }
        tutupWindow();
    }

    @FXML
    private void handleTutup() {
        tutupWindow();
    }

    private void tutupWindow() {
        Stage stage = (Stage) tutupButton.getScene().getWindow();
        stage.close();
    }
}