package com.example.taskmanagement.utils;

import com.example.taskmanagement.components.CalendarView;
import com.example.taskmanagement.models.Task;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class TaskManager {
    private final Map<String, List<Task>> userTasks = new HashMap<>();
    private Schedule schedule;
    private CalendarView calendarView;

    public Map<String, List<Task>> getAllTasks() {
        return userTasks;
    }

    // Allow Schedule to be set
    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    public void setCalendarView(CalendarView calendarView) {
        this.calendarView = calendarView;
    }

    // Add a task for a specific user
    public void addTask(String username, Task task) {
        userTasks.computeIfAbsent(username, k -> new ArrayList<>()).add(task);
        saveTasks();

        // Notify the schedule
        if (schedule != null) {
            schedule.onTaskChanged();
        }
        // Notify the calendar
        if (calendarView != null) {
            calendarView.refresh();
        }
    }

    // Edit a task for a user
    public void editTask(String username, int taskIndex, Task updatedTask) {
        List<Task> tasks = userTasks.get(username);
        if (tasks != null && taskIndex >= 0 && taskIndex < tasks.size()) {
            tasks.set(taskIndex, updatedTask);
            saveTasks();

            // Notify the schedule
            if (schedule != null) {
                schedule.onTaskChanged();
            }
            if (calendarView != null) {
                calendarView.refresh();
            }
        }
    }

    // Delete a task for a user
    public void deleteTask(String username, int taskIndex) {
        List<Task> tasks = userTasks.get(username);
        if (tasks != null && taskIndex >= 0 && taskIndex < tasks.size()) {
            tasks.remove(taskIndex);
            saveTasks();

            // Notify the schedule
            if (schedule != null) {
                schedule.onTaskChanged();
            }
            if (calendarView != null) {
                calendarView.refresh();
            }
        }
    }

    // Get tasks for a specific user
    public List<Task> getTasks(String username) {
        return userTasks.getOrDefault(username, new ArrayList<>());
    }

    // Remove all tasks for a user (e.g., on account deletion)
    public void clearTasks(String username) {
        userTasks.remove(username);
        saveTasks();
    }

    // Save tasks to a JSON file
    private void saveTasks() {
        try (Writer writer = new FileWriter("tasks.json")) {
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter()) // Ensure custom adapter is used
                    .create();
            gson.toJson(userTasks, writer);
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }

    public void loadTasks() {
        File file = new File("tasks.json");
        if (!file.exists() || file.length() == 0) {
            System.out.println("No tasks to load or file is empty.");
            return;
        }

        try (Reader reader = new FileReader("tasks.json")) {
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter()) // Ensure custom adapter is used
                    .create();
            Type type = new TypeToken<Map<String, List<Task>>>() {}.getType();
            Map<String, List<Task>> loadedTasks = gson.fromJson(reader, type);

            if (loadedTasks != null) {
                userTasks.putAll(loadedTasks);
            } else {
                System.out.println("No tasks loaded. The file might be empty or improperly formatted.");
            }
        } catch (IOException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        } catch (JsonSyntaxException e) {
            System.err.println("Error parsing tasks.json: " + e.getMessage());
            // Optional: You can reset the file to avoid further crashes.
            resetTasksFile();
        }
    }

    // Reset the tasks.json file in case of corruption
    private void resetTasksFile() {
        File file = new File("tasks.json");
        if (file.exists()) {
            boolean deleted = file.delete();
            if (deleted) {
                System.out.println("Corrupted tasks.json file deleted. A new file will be created.");
            }
        }
    }

}
