package com.example.taskmanagement.models;

import java.time.LocalTime;

public class ScheduledTask {
    private final Task task;
    private final LocalTime startTime;
    private final LocalTime endTime;

    public ScheduledTask(Task task, LocalTime startTime, LocalTime endTime) {
        this.task = task;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Task getTask() {
        return task;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getDuration() {
        return task.getDuration();
    }
}

