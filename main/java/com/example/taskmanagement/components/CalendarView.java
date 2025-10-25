package com.example.taskmanagement.components;

import com.example.taskmanagement.models.ScheduledTask;
import com.example.taskmanagement.utils.Schedule;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class CalendarView {
    private final GridPane calendarGrid;
    private Label monthLabel;
    private YearMonth currentMonth;
    private final Schedule schedule;
    private final TaskListPane taskListPane;
    private LocalDate selectedDay;

    public CalendarView(Schedule schedule, TaskListPane taskListPane) {
        this.schedule = schedule;
        this.taskListPane = taskListPane;
        this.currentMonth = YearMonth.now();
        this.calendarGrid = new GridPane();
        calendarGrid.setHgap(10);
        calendarGrid.setVgap(10);
        calendarGrid.setPadding(new Insets(10));
    }

    public VBox getView() {
        VBox calendarLayout = new VBox(10);
        calendarLayout.setStyle("-fx-padding: 10;");
        calendarLayout.setAlignment(Pos.TOP_CENTER);

        HBox navigationBar = createNavigationBar();
        navigationBar.setAlignment(Pos.CENTER);
        navigationBar.setPadding(new Insets(10, 0, 10, 0));

        populateCalendar(currentMonth);

        calendarLayout.getChildren().addAll(navigationBar, calendarGrid);
        return calendarLayout;
    }

    private HBox createNavigationBar() {
        HBox navigationBar = new HBox(10);
        Button prevButton = new Button("<");
        prevButton.setOnAction(e -> updateCalendar(currentMonth.minusMonths(1)));

        Button nextButton = new Button(">");
        nextButton.setOnAction(e -> updateCalendar(currentMonth.plusMonths(1)));

        monthLabel = new Label(getMonthYearString(currentMonth));
        monthLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        navigationBar.getChildren().addAll(prevButton, monthLabel, nextButton);
        return navigationBar;
    }

    private void updateCalendar(YearMonth newMonth) {
        currentMonth = newMonth;
        monthLabel.setText(getMonthYearString(currentMonth));
        populateCalendar(currentMonth);
    }

    private void populateCalendar(YearMonth month) {
        calendarGrid.getChildren().clear();

        // Days of the week headers
        String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (int i = 0; i < daysOfWeek.length; i++) {
            Label dayLabel = new Label(daysOfWeek[i]);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-alignment: center; -fx-padding: 13");
            GridPane.setHgrow(dayLabel, Priority.ALWAYS);
            calendarGrid.add(dayLabel, i, 0);
        }

        // Days of the month
        LocalDate firstDayOfMonth = month.atDay(1);
        int dayOfWeekOffset = firstDayOfMonth.getDayOfWeek().getValue() % 7;
        int daysInMonth = month.lengthOfMonth();

        int row = 1;
        int col = dayOfWeekOffset;
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate currentDate = month.atDay(day);
            List<ScheduledTask> tasksForDay = schedule.getTasksForDay(currentDate);

            Label dayLabel = new Label(String.valueOf(day));
            dayLabel.setStyle(
                    "-fx-background-color: #ffffff; " +
                            "-fx-border-color: #ccc; " +
                            "-fx-alignment: center; " +
                            "-fx-font-size: 16px;"
            );
            dayLabel.setOnMouseClicked(e -> {
                selectedDay = currentDate; // Update selected day
                taskListPane.updateTaskList(tasksForDay); // Update TaskListPane
            });

            dayLabel.setMinSize(50, 50);
            dayLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

            GridPane.setHgrow(dayLabel, Priority.ALWAYS);
            GridPane.setVgrow(dayLabel, Priority.ALWAYS);
            calendarGrid.add(dayLabel, col, row);

            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    }

    private String getMonthYearString(YearMonth month) {
        return month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear();
    }

    public void refresh() {
        populateCalendar(currentMonth);
        if (selectedDay != null) {
            List<ScheduledTask> tasksForDay = schedule.getTasksForDay(selectedDay);
            taskListPane.updateTaskList(tasksForDay); // Refresh task list for selected day
        } else {
            taskListPane.clearTaskList(); // Clear if no day is selected
        }
    }
}
