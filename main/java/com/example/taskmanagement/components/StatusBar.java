package com.example.taskmanagement.components;

import javafx.scene.control.Label;

public class StatusBar {
    private Label statusLabel;

    public StatusBar() {
        statusLabel = new Label("Status: Logged in as Guest");
        statusLabel.setStyle("-fx-padding: 5; -fx-background-color: #e0e0e0;");
    }

    public Label getLabel() {
        return statusLabel;
    }

    public void updateStatus(String username) {
        if (username == null || username.isEmpty()) {
            statusLabel.setText("Status: Logged in as Guest");
        } else {
            statusLabel.setText("Status: Logged in as " + username);
        }
    }
}
