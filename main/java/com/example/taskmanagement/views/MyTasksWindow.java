package com.example.taskmanagement.views;

import com.example.taskmanagement.models.Task;
import com.example.taskmanagement.utils.TaskManager;
import com.example.taskmanagement.utils.UserManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class MyTasksWindow {
    private final TaskManager taskManager;
    private TableView<Task> tableView;

    public MyTasksWindow(TaskManager taskManager) {
        this.taskManager = taskManager;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("My Tasks");
        stage.initModality(Modality.APPLICATION_MODAL);

        // Create the TableView
        tableView = new TableView<>();
        tableView.setItems(getTaskList());

        // Define columns
        TableColumn<Task, String> titleColumn = new TableColumn<>("Title");
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Task, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Task, String> deadlineColumn = new TableColumn<>("Deadline");
        deadlineColumn.setCellValueFactory(cellData -> {
            if (cellData.getValue().getDeadline() != null) {
                String formattedDate = cellData.getValue()
                        .getDeadline()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                return new javafx.beans.property.SimpleStringProperty(formattedDate);
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        TableColumn<Task, Integer> priorityColumn = new TableColumn<>("Priority");
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));

        TableColumn<Task, Integer> durationColumn = new TableColumn<>("Duration");
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));

        // Add columns to the TableView
        tableView.getColumns().addAll(titleColumn, descriptionColumn, deadlineColumn, priorityColumn, durationColumn);

        // Create Delete button
        Button deleteButton = new Button("Delete Task");
        deleteButton.setDisable(true); // Initially disabled
        deleteButton.disableProperty().bind(tableView.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.setOnAction(e -> handleDeleteTask());

        // Create Edit button
        Button editButton = new Button("Edit Task");
        editButton.setDisable(true); // Initially disabled
        editButton.disableProperty().bind(tableView.getSelectionModel().selectedItemProperty().isNull());
        editButton.setOnAction(e -> handleEditTask());

        // Layout
        VBox layout = new VBox(10, tableView, editButton, deleteButton);
        layout.setSpacing(15);

        // Add mouse click listener to deselect when clicking outside the TableView
        layout.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
            if (!tableView.isHover()) {
                tableView.getSelectionModel().clearSelection();
            }
        });

        Scene scene = new Scene(layout, 700, 500);

        // Set up the stage
        stage.setScene(scene);
        stage.show();
    }

    private ObservableList<Task> getTaskList() {
        String username = UserManager.getCurrentUser();
        return FXCollections.observableArrayList(taskManager.getTasks(username));
    }

    private void handleDeleteTask() {
        String username = UserManager.getCurrentUser();
        if (username == null || username.equals("Guest")) {
            showError("You must be logged in to manage tasks.");
            return;
        }

        // Get the selected task
        Task selectedTask = tableView.getSelectionModel().getSelectedItem();
        if (selectedTask != null) {
            // Remove the selected task
            taskManager.deleteTask(username, tableView.getItems().indexOf(selectedTask));
            tableView.getItems().remove(selectedTask); // Refresh the TableView
            showInfo("Task deleted successfully.");
        }
    }

    private void handleEditTask() {
        String username = UserManager.getCurrentUser();
        if (username == null || username.equals("Guest")) {
            showError("You must be logged in to manage tasks.");
            return;
        }

        // Get the selected task
        Task selectedTask = tableView.getSelectionModel().getSelectedItem();
        if (selectedTask != null) {
            // Open the TaskManagementWindow with prefilled data
            TaskManagementWindow taskManagementWindow = new TaskManagementWindow(taskManager);
            taskManagementWindow.showEditTaskWindow(selectedTask, this::refreshTableView);
        } else {
            showError("Please select a task to edit.");
        }
    }

    // Refresh the TableView to display updated tasks
    private void refreshTableView() {
        tableView.setItems(FXCollections.observableArrayList(taskManager.getTasks(UserManager.getCurrentUser())));
        tableView.refresh(); // Force the TableView to refresh its content
    }


    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
