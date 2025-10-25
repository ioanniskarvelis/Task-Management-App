package com.example.taskmanagement.utils;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane ;

import java.util.HashMap;
import java.util.Map;

public class UserActions {

    public static void handleLogin() {
        // Dialog to collect username and password
        Dialog<Map<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Login");
        dialog.setHeaderText("Enter your username and password:");

        // Create input fields
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.add(new Label("Username:"), 0, 0);
        gridPane.add(usernameField, 1, 0);
        gridPane.add(new Label("Password:"), 0, 1);
        gridPane.add(passwordField, 1, 1);

        dialog.getDialogPane().setContent(gridPane);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                Map<String, String> result = new HashMap<>();
                result.put("username", usernameField.getText());
                result.put("password", passwordField.getText());
                return result;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(credentials -> {
            String username = credentials.get("username");
            String password = credentials.get("password");

            if (username.isEmpty() || password.isEmpty()) {
                showError("Both username and password must be provided.");
            } else if (!ProfileManager.validateProfile(username, password)) {
                showError("Invalid username or password.");
            } else {
                UserManager.login(username);
                showInfo("Welcome, " + username + "!");
            }
        });
    }


    public static void handleLogout() {
        UserManager.logout();
        showInfo("You have been logged out. Logged in as Guest.");
    }

    public static void handleCreateProfile() {
        // Dialog to collect username and password
        Dialog<Map<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Create Profile");
        dialog.setHeaderText("Enter a username and password:");

        // Create input fields
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.add(new Label("Username:"), 0, 0);
        gridPane.add(usernameField, 1, 0);
        gridPane.add(new Label("Password:"), 0, 1);
        gridPane.add(passwordField, 1, 1);

        dialog.getDialogPane().setContent(gridPane);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                Map<String, String> result = new HashMap<>();
                result.put("username", usernameField.getText());
                result.put("password", passwordField.getText());
                return result;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            String username = result.get("username");
            String password = result.get("password");

            if (username.isEmpty() || password.isEmpty()) {
                showError("Both username and password must be provided.");
            } else if (ProfileManager.isUsernameTaken(username)) {
                showError("Username is already taken. Please choose another.");
            } else if (ProfileManager.createProfile(username, password)) {
                showInfo("Profile created successfully! You can now log in.");
            } else {
                showError("An error occurred while creating the profile.");
            }
        });
    }

    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
