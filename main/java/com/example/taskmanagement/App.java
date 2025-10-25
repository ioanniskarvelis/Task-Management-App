package com.example.taskmanagement;

import com.example.taskmanagement.components.CalendarView;
import com.example.taskmanagement.components.MenuBarComponent;
import com.example.taskmanagement.components.StatusBar;
import com.example.taskmanagement.components.TaskListPane;
import com.example.taskmanagement.utils.TaskManager;
import com.example.taskmanagement.utils.UserActions;
import com.example.taskmanagement.utils.UserManager;
import com.example.taskmanagement.utils.Schedule;
import com.example.taskmanagement.views.MyTasksWindow;
import com.example.taskmanagement.views.TaskManagementWindow;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {
    private StatusBar statusBar;
    private MenuBarComponent menuBarComponent;
    private TaskManager taskManager;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Task Management Application");

        // Initialize TaskManager and related windows
        taskManager = new TaskManager();
        taskManager.loadTasks();

        Schedule schedule = new Schedule(taskManager);
        taskManager.setSchedule(schedule);

        TaskListPane taskListPane = new TaskListPane();
        CalendarView calendarView = new CalendarView(schedule, taskListPane);
        taskManager.setCalendarView(calendarView);

        schedule.setCalendarView(calendarView); // Link Schedule and CalendarView
        schedule.setTaskListPane(taskListPane);

        TaskManagementWindow taskManagementWindow = new TaskManagementWindow(taskManager);
        MyTasksWindow myTasksWindow = new MyTasksWindow(taskManager);


        // Create the main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setCenter(calendarView.getView());
        mainLayout.setRight(taskListPane.getPane());

        menuBarComponent = new MenuBarComponent();
        statusBar = new StatusBar();
        mainLayout.setTop(menuBarComponent.getMenuBar());

        // Add scheduling algorithm selector
        ChoiceBox<String> algorithmSelector = new ChoiceBox<>();
        algorithmSelector.getItems().addAll("SJN", "LLF", "RR"); // Add supported algorithms
        algorithmSelector.setValue("SJN"); // Set default value
        algorithmSelector.setDisable(true);
        algorithmSelector.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            schedule.setSchedulingAlgorithm(newVal); // Update the schedule algorithm
            calendarView.refresh(); // Refresh the calendar to reflect new scheduling
        });

        HBox bottomPane = new HBox(10, statusBar.getLabel(), algorithmSelector);
        bottomPane.setStyle("-fx-padding: 10;");

        mainLayout.setBottom(bottomPane);

        // Set up scene
        Scene scene = new Scene(mainLayout, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Set initial menu state
        updateMenuItems();

        // Link user menu actions
        menuBarComponent.getLoginMenuItem().setOnAction(e -> {
            UserActions.handleLogin();
            statusBar.updateStatus(UserManager.getCurrentUser());
            updateMenuItems();
            algorithmSelector.setDisable(false);
        });

        menuBarComponent.getLogoutMenuItem().setOnAction(e -> {
            UserActions.handleLogout();
            statusBar.updateStatus(UserManager.getCurrentUser());
            updateMenuItems();
            algorithmSelector.setDisable(true);
        });

        menuBarComponent.getCreateProfileMenuItem().setOnAction(e -> UserActions.handleCreateProfile());

        // Link New Task and My Tasks actions
        menuBarComponent.getNewTaskMenuItem().setOnAction(e -> taskManagementWindow.showAddTaskWindow(null));

        menuBarComponent.getMyTasksMenuItem().setOnAction(e -> myTasksWindow.show());
    }

    private void updateMenuItems() {
        boolean isLoggedIn = !UserManager.isGuest();
        menuBarComponent.updateUserMenuItems(isLoggedIn);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
