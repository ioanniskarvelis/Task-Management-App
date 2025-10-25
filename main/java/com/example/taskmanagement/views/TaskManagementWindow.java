package com.example.taskmanagement.views;

import com.example.taskmanagement.models.Task;
import com.example.taskmanagement.utils.TaskManager;
import com.example.taskmanagement.utils.UserManager;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDateTime;

public class TaskManagementWindow {
    private final TaskManager taskManager;

    public TaskManagementWindow(TaskManager taskManager) {
        this.taskManager = taskManager;
    }

    public void showAddTaskWindow(Runnable refreshCallback) {
        showTaskWindow("Add Task", null, refreshCallback);
    }

    public void showEditTaskWindow(Task task, Runnable refreshCallback) {
        showTaskWindow("Edit Task", task, refreshCallback);
    }

    private void showTaskWindow(String title, Task task, Runnable refreshCallback) {
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.initModality(Modality.APPLICATION_MODAL);

        // Form fields
        TextField titleField = new TextField(task != null ? task.getTitle() : "");
        TextArea descriptionField = new TextArea(task != null ? task.getDescription() : "");
        DatePicker deadlinePicker = new DatePicker(task != null ? task.getDeadline().toLocalDate() : null);
        Spinner<Integer> durationSpinner = new Spinner<>(1, 24, task != null ? task.getDuration() : 1);
        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("High", "Medium", "Low");
        priorityBox.setValue(task != null ? getPriorityString(task.getPriority()) : "Medium");

        // Improve size of the fields
        titleField.setPrefWidth(300); // Adjust width for better visibility
        descriptionField.setPrefWidth(300);
        descriptionField.setPrefHeight(100); // Increase height for multi-line descriptions
        deadlinePicker.setPrefWidth(200);
        durationSpinner.setPrefWidth(100);
        priorityBox.setPrefWidth(150);

        // Layout
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(15);
        grid.setVgap(15);

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descriptionField, 1, 1);
        grid.add(new Label("Deadline:"), 0, 2);
        grid.add(deadlinePicker, 1, 2);
        grid.add(new Label("Duration (hours):"), 0, 3);
        grid.add(durationSpinner, 1, 3);
        grid.add(new Label("Priority:"), 0, 4);
        grid.add(priorityBox, 1, 4);

        // Buttons
        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");

        saveButton.setOnAction(e -> {
            if (validateInputs(titleField, deadlinePicker, priorityBox)) {
                handleSave(task, titleField, descriptionField, deadlinePicker, durationSpinner, priorityBox);
                stage.close();

                // Notify parent window to refresh
                if (refreshCallback != null) {
                    refreshCallback.run();
                }
            }
        });


        cancelButton.setOnAction(e -> stage.close());

        grid.add(saveButton, 0, 5);
        grid.add(cancelButton, 1, 5);

        Scene scene = new Scene(grid, 450, 400);
        stage.setScene(scene);
        stage.show();
    }

    private boolean validateInputs(TextField titleField, DatePicker deadlinePicker, ComboBox<String> priorityBox) {
        if (titleField.getText().isEmpty() || deadlinePicker.getValue() == null || priorityBox.getValue() == null) {
            showError("All fields must be filled out.");
            return false;
        }
        return true;
    }

    private void handleSave(Task task, TextField titleField, TextArea descriptionField, DatePicker deadlinePicker,
                            Spinner<Integer> durationSpinner, ComboBox<String> priorityBox) {
        String username = UserManager.getCurrentUser();
        if (username == null || username.equals("Guest")) {
            showError("You must be logged in to manage tasks.");
            return;
        }

        String title = titleField.getText();
        String description = descriptionField.getText();
        LocalDateTime deadline = deadlinePicker.getValue().atStartOfDay();
        int duration = durationSpinner.getValue();
        int priority = getPriorityValue(priorityBox.getValue());

        if (task != null) {
            // Edit task
            task.setTitle(title);
            task.setDescription(description);
            task.setDeadline(deadline);
            task.setDuration(duration);
            task.setPriority(priority);
            taskManager.editTask(username, taskManager.getTasks(username).indexOf(task), task);
        } else {
            // Add new task

            Task newTask = new Task(title, description, deadline, LocalDateTime.now(), priority, duration, username);
            taskManager.addTask(username, newTask);
        }
    }

    private int getPriorityValue(String priority) {
        switch (priority) {
            case "High": return 1;
            case "Medium": return 2;
            case "Low": return 3;
            default: return 2;
        }
    }

    private String getPriorityString(int priority) {
        switch (priority) {
            case 1: return "High";
            case 2: return "Medium";
            case 3: return "Low";
            default: return "Medium";
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
