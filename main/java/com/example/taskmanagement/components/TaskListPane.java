package com.example.taskmanagement.components;

import com.example.taskmanagement.models.ScheduledTask;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.shape.Line;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaskListPane {
    private final VBox taskListPane;
    private final ListView<ScheduledTask> taskListView;

    public TaskListPane() {
        taskListPane = new VBox();
        taskListPane.setSpacing(10);

        Label titleLabel = new Label("Tasks");
        titleLabel.setStyle("-fx-font-size: 18px; " +
                "-fx-font-weight: bold; -fx-padding: 10; " +
                "-fx-alignment: center");
        taskListView = new ListView<>();
        taskListView.setCellFactory(new TaskCellFactory());
        taskListPane.getChildren().addAll(titleLabel, taskListView);
    }

    public VBox getPane() {
        return taskListPane;
    }


    public void updateTaskList(List<ScheduledTask> tasksForDay) {
        taskListView.getItems().clear();
        tasksForDay.sort((t1, t2)
                -> t1.getStartTime().compareTo(t2.getStartTime())); // Sort by start time
        taskListView.getItems().addAll(tasksForDay);
    }

    public void clearTaskList() {
        taskListView.getItems().clear();
    }

    private static class TaskCellFactory implements Callback<ListView<ScheduledTask>, ListCell<ScheduledTask>> {
        @Override
        public ListCell<ScheduledTask> call(ListView<ScheduledTask> listView) {
            return new TaskCell();
        }
    }

    // Custom ListCell to display task details
    private static class TaskCell extends ListCell<ScheduledTask> {
        @Override
        protected void updateItem(ScheduledTask task, boolean empty) {
            super.updateItem(task, empty);

            if (empty || task == null) {
                setText(null);
                setGraphic(null);
            } else {
                VBox cellContent = new VBox(5);
                cellContent.setStyle("-fx-padding: 10; -fx-border-color: #ccc; -fx-border-width: 0 0 1 0;");

                String taskInfo = String.format(
                        "Title: %s\nStart: %s\nEnd: %s",
                        task.getTask().getTitle(),
                        task.getStartTime(),
                        task.getEndTime()
                );
                String taskDetails = String.format(
                        "Creator: %s\nPriority: %d\nDeadline: %s",
                        task.getTask().getCreator(),
                        task.getTask().getPriority(),
                        task.getTask().getDeadline().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                );

                Line separator = new Line(0, 0, 400, 0);
                separator.setStyle("-fx-stroke: #ccc; -fx-stroke-width: 1;");

                cellContent.getChildren().addAll(
                        new javafx.scene.control.Label(taskInfo),
                        new javafx.scene.control.Label(taskDetails),
                        separator
                );

                setGraphic(cellContent);
            }
        }
    }
}


