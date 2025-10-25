package com.example.taskmanagement.utils;

import com.example.taskmanagement.models.ScheduledTask;

import java.time.LocalDate;

public class ScheduledTaskWithUser {
    private final String username;
    private final LocalDate date;
    private final ScheduledTask scheduledTask;

    public ScheduledTaskWithUser(String username, LocalDate date, ScheduledTask scheduledTask) {
        this.username = username;
        this.date = date;
        this.scheduledTask = scheduledTask;
    }

    public String getUsername() {
        return username;
    }

    public LocalDate getDate() {
        return date;
    }

    public ScheduledTask getScheduledTask() {
        return scheduledTask;
    }
}

