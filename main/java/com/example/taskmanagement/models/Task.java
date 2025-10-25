package com.example.taskmanagement.models;

import java.time.LocalDateTime;

public class Task {
    private String title;
    private String description;
    private LocalDateTime deadline;
    private LocalDateTime arrivalTime;
    private int priority; // 1 = High, 2 = Medium, 3 = Low
    private int duration; // in hours
    private String creator;

    public Task(String title, String description, LocalDateTime deadline, LocalDateTime arrivalTime, int priority, int duration, String creator) {
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.arrivalTime = arrivalTime;
        this.priority = priority;
        this.duration = duration;
        this.creator = creator;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public String getCreator(){
        return creator;
    }

}
