package com.example.taskmanagement.utils;

import com.example.taskmanagement.components.CalendarView;
import com.example.taskmanagement.components.TaskListPane;
import com.example.taskmanagement.models.ScheduledTask;
import com.example.taskmanagement.models.Task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class Schedule {
    private final TaskManager taskManager;
    private final Map<String, Map<LocalDate, List<ScheduledTask>>> userSchedules = new HashMap<>();
    private final Map<LocalDate, List<ScheduledTask>> systemSchedule = new HashMap<>();
    private static final int DAILY_USER_WORK_HOURS = 8;
    private static final LocalTime SYSTEM_START_TIME = LocalTime.of(9, 0); // Midnight
    private static final LocalTime SYSTEM_END_TIME = LocalTime.of(23, 59); // End of the day
    private CalendarView calendarView;
    private String schedulingAlgorithm = "SJN"; // Default algorithm
    private TaskListPane taskListPane;

    public Schedule(TaskManager taskManager) {
        this.taskManager = taskManager;
        rescheduleAll(); // Initial scheduling
    }

    public void setSchedulingAlgorithm(String algorithm) {
        this.schedulingAlgorithm = algorithm;
        rescheduleAll(); // Automatically reschedule when switching algorithms
        // Notify the CalendarView to refresh
        if (calendarView != null) {
            calendarView.refresh();
        }
        if (taskListPane != null) {
            taskListPane.clearTaskList(); // Clear task list when switching algorithms
        }
    }
    public void setTaskListPane(TaskListPane taskListPane) {
        this.taskListPane = taskListPane;
    }

    public String getSchedulingAlgorithm() {
        return schedulingAlgorithm;
    }

    public void rescheduleAll() {
        userSchedules.clear();
        systemSchedule.clear();

        // Collect tasks from all users
        List<Task> allTasks = new ArrayList<>();
        taskManager.getAllTasks().values().forEach(allTasks::addAll);

        // Apply the scheduling algorithm
        List<ScheduledTask> scheduledTasks;
        switch (schedulingAlgorithm.toUpperCase()) {
            case "LLF":
                scheduledTasks = scheduleByLLF(allTasks);
                break;
            case "RR":
                scheduledTasks = scheduleByRR(allTasks, 1); // Example: 1-hour time quantum
                break;
            default:
                scheduledTasks = scheduleBySJN(allTasks); // Default: SJN-based
        }

        // Distribute tasks considering the daily limit
        if ("RR".equalsIgnoreCase(schedulingAlgorithm)) {
            // Ensure Round Robin schedules are handled specifically
            scheduledTasks.forEach(task -> distributeForRoundRobin(task));
        } else {
            distributeScheduledTasks(scheduledTasks);
        }

        saveScheduleToFile();
    }

    private void distributeForRoundRobin(ScheduledTask scheduledTask) {
        String creator = scheduledTask.getTask().getCreator();
        LocalDate scheduledDate = LocalDate.from(scheduledTask.getStartTime().atDate(LocalDate.now()));
        int taskDuration = (int) java.time.Duration.between(
                scheduledTask.getStartTime(),
                scheduledTask.getEndTime()
        ).toHours();

        // Keep trying next days until we find a suitable slot
        boolean taskScheduled = false;
        while (!taskScheduled) {
            // Get existing tasks for the user on this day
            List<ScheduledTask> existingTasks = userSchedules
                    .computeIfAbsent(creator, k -> new HashMap<>())
                    .computeIfAbsent(scheduledDate, k -> new ArrayList<>());

            // Calculate total hours already scheduled for this day
            int scheduledHours = existingTasks.stream()
                    .mapToInt(task -> (int) java.time.Duration.between(
                            task.getStartTime(),
                            task.getEndTime()
                    ).toHours())
                    .sum();

            // Check if adding this task would exceed daily limit
            if (scheduledHours + taskDuration > DAILY_USER_WORK_HOURS) {
                // Move to next day
                scheduledDate = scheduledDate.plusDays(1);
                continue;
            }

            // Find next available time slot for this day
            LocalTime nextAvailableTime = findNextAvailableTimeSlot(
                    userSchedules.get(creator),
                    scheduledDate,
                    taskDuration
            );

            // If no slot available on this day, try next day
            if (nextAvailableTime == null) {
                scheduledDate = scheduledDate.plusDays(1);
                continue;
            }

            // Create new scheduled task with proper time slot
            ScheduledTask adjustedTask = new ScheduledTask(
                    scheduledTask.getTask(),
                    nextAvailableTime,
                    nextAvailableTime.plusHours(taskDuration)
            );

            // Add the task to both schedules
            existingTasks.add(adjustedTask);
            systemSchedule.computeIfAbsent(scheduledDate, k -> new ArrayList<>())
                    .add(adjustedTask);

            // Sort tasks by start time
            existingTasks.sort(Comparator.comparing(ScheduledTask::getStartTime));
            systemSchedule.get(scheduledDate).sort(Comparator.comparing(ScheduledTask::getStartTime));

            taskScheduled = true;
        }
    }

    private void distributeScheduledTasks(List<ScheduledTask> scheduledTasks) {
        Map<String, Map<LocalDate, Integer>> dailyUsage = new HashMap<>();

        for (ScheduledTask scheduledTask : scheduledTasks) {
            String creator = scheduledTask.getTask().getCreator();
            LocalDate day = scheduledTask.getTask().getDeadline().toLocalDate();
            int remainingDuration = scheduledTask.getDuration();

            dailyUsage.computeIfAbsent(creator, k -> new HashMap<>());

            while (remainingDuration > 0) {
                int usedHours = dailyUsage.get(creator).getOrDefault(day, 0);
                int availableHours = DAILY_USER_WORK_HOURS - usedHours;

                if (availableHours > 0) {
                    int hoursToSchedule = Math.min(remainingDuration, availableHours);

                    // Schedule this portion
                    LocalTime startTime = findNextAvailableTimeSlot(userSchedules.computeIfAbsent(creator, k -> new HashMap<>()), day, hoursToSchedule);
                    if (startTime == null) {
                        day = day.plusDays(1); // Move to the next day
                        continue;
                    }

                    LocalTime endTime = startTime.plusHours(hoursToSchedule);
                    ScheduledTask partialTask = new ScheduledTask(scheduledTask.getTask(), startTime, endTime);

                    // Add to user and global schedules
                    userSchedules.get(creator).computeIfAbsent(day, k -> new ArrayList<>()).add(partialTask);
                    systemSchedule.computeIfAbsent(day, k -> new ArrayList<>()).add(partialTask);

                    dailyUsage.get(creator).put(day, usedHours + hoursToSchedule);
                    remainingDuration -= hoursToSchedule;
                } else {
                    day = day.plusDays(1);
                }
            }
        }
    }

    /**
     * Schedule tasks using Least Laxity First (LLF) algorithm.
     */
    private List<ScheduledTask> scheduleByLLF(List<Task> tasks) {
        List<Task> remainingTasks = new ArrayList<>(tasks);
        List<ScheduledTask> scheduledTasks = new ArrayList<>();
        LocalTime currentTime = SYSTEM_START_TIME;

        while (!remainingTasks.isEmpty()) {
            // Create a final copy of currentTime for the lambda expression
            final LocalTime finalCurrentTime = currentTime;

            // Calculate laxity for each task
            Map<Task, Integer> laxityMap = remainingTasks.stream()
                    .collect(Collectors.toMap(
                            task -> task,
                            task -> calculateLaxity(task, finalCurrentTime)
                    ));

            // Find the task with the least laxity
            Task leastLaxityTask = Collections.min(laxityMap.entrySet(), Map.Entry.comparingByValue()).getKey();

            // Schedule the task
            LocalTime startTime = currentTime;
            LocalTime endTime = startTime.plusHours(leastLaxityTask.getDuration());
            scheduledTasks.add(new ScheduledTask(leastLaxityTask, startTime, endTime));

            // Update the current time and remove the scheduled task
            currentTime = endTime;
            remainingTasks.remove(leastLaxityTask);
        }

        return scheduledTasks;
    }


    /**
     * Calculate the laxity of a task.
     * L = d_i - (t + C_i)
     */
    private int calculateLaxity(Task task, LocalTime currentTime) {
        // Get task's arrival time as LocalTime
        LocalTime arrivalTime = task.getArrivalTime().toLocalTime();
        LocalTime deadline = task.getDeadline().toLocalTime();
        int remainingExecutionTime = task.getDuration();

        // If current time is before arrival time, task isn't available yet
        if (currentTime.isBefore(arrivalTime)) {
            return Integer.MAX_VALUE;
        }

        // Calculate minutes from current time (or arrival time if later) until deadline
        int effectiveStartMinutes = Math.max(
                currentTime.getHour() * 60 + currentTime.getMinute(),
                arrivalTime.getHour() * 60 + arrivalTime.getMinute()
        );
        int deadlineMinutes = deadline.getHour() * 60 + deadline.getMinute();
        int timeToDeadline = deadlineMinutes - effectiveStartMinutes;

        // If not enough time until deadline, task is infeasible
        if (timeToDeadline < remainingExecutionTime * 60) {
            return Integer.MAX_VALUE;
        }

        // Calculate laxity based on available time window
        return timeToDeadline - (remainingExecutionTime * 60);
    }

    private List<ScheduledTask> scheduleBySJN(List<Task> tasks) {
        // Sort by arrival time to simulate task arrivals
        tasks.sort(Comparator.comparing(Task::getArrivalTime, Comparator.nullsFirst(Comparator.naturalOrder())));

        List<ScheduledTask> scheduledTasks = new ArrayList<>();
        LocalTime currentTime = SYSTEM_START_TIME;

        // Maintain a priority queue of available tasks based on duration
        PriorityQueue<Task> availableTasks = new PriorityQueue<>(Comparator.comparing(Task::getDuration));

        int index = 0; // Index for iterating over tasks

        while (!availableTasks.isEmpty() || index < tasks.size()) {
            // Add all tasks that have arrived by currentTime to the availableTasks queue
            while (index < tasks.size() &&
                    tasks.get(index).getArrivalTime().toLocalTime().isBefore(currentTime.plusSeconds(1))) {
                availableTasks.add(tasks.get(index));
                index++;
            }

            // If no tasks are available, move to the next arrival time
            if (availableTasks.isEmpty()) {
                currentTime = tasks.get(index).getArrivalTime().toLocalTime();
                continue;
            }

            // Schedule the task with the shortest duration
            Task task = availableTasks.poll();
            LocalTime startTime = currentTime;
            LocalTime endTime = startTime.plusHours(task.getDuration());
            scheduledTasks.add(new ScheduledTask(task, startTime, endTime));

            // Update current time
            currentTime = endTime;
        }

        return scheduledTasks;
    }


    /**
     * Schedule tasks using Round Robin (RR) algorithm with daily work hour limits.
     * Uses existing findNextAvailableTimeSlot method for overlap prevention.
     */
    private List<ScheduledTask> scheduleByRR(List<Task> tasks, int timeQuantumHours) {
        List<ScheduledTask> scheduledTasks = new ArrayList<>();
        Map<String, Integer> remainingDurations = new HashMap<>();
        Queue<Task> activeQueue = new LinkedList<>();
        PriorityQueue<Task> pendingQueue = new PriorityQueue<>(
                Comparator.comparing(Task::getArrivalTime)
        );

        // Initially, all tasks go to pending queue
        pendingQueue.addAll(tasks);

        // Start with the earliest arrival time
        if (pendingQueue.isEmpty()) {
            return scheduledTasks;
        }

        // Use the actual arrival date and time from the first task
        LocalDateTime currentDateTime = pendingQueue.peek().getArrivalTime();

        // Initialize with system start time if current time is before it
        if (currentDateTime.toLocalTime().isBefore(SYSTEM_START_TIME)) {
            currentDateTime = LocalDateTime.of(currentDateTime.toLocalDate(), SYSTEM_START_TIME);
        }

        while (!pendingQueue.isEmpty() || !activeQueue.isEmpty()) {
            // Check for newly arrived tasks
            while (!pendingQueue.isEmpty() &&
                    !pendingQueue.peek().getArrivalTime().minusMinutes(1).isAfter(currentDateTime)) {
                Task arrivedTask = pendingQueue.poll();
                activeQueue.offer(arrivedTask);
                remainingDurations.putIfAbsent(arrivedTask.getTitle(), arrivedTask.getDuration());
            }

            if (activeQueue.isEmpty()) {
                if (!pendingQueue.isEmpty()) {
                    LocalDateTime nextArrival = pendingQueue.peek().getArrivalTime();
                    // If next arrival is on the same day but before system start time,
                    // adjust to system start time
                    if (nextArrival.toLocalDate().equals(currentDateTime.toLocalDate()) &&
                            nextArrival.toLocalTime().isBefore(SYSTEM_START_TIME)) {
                        currentDateTime = LocalDateTime.of(nextArrival.toLocalDate(), SYSTEM_START_TIME);
                    } else {
                        currentDateTime = nextArrival;
                    }
                    continue;
                }
                break;
            }

            // Get next task from active queue
            Task currentTask = activeQueue.poll();
            int remainingDuration = remainingDurations.get(currentTask.getTitle());
            int executionTime = Math.min(remainingDuration, timeQuantumHours);

            // Handle system time constraints
            LocalTime currentTime = currentDateTime.toLocalTime();
            if (currentTime.isBefore(SYSTEM_START_TIME)) {
                currentDateTime = LocalDateTime.of(currentDateTime.toLocalDate(), SYSTEM_START_TIME);
                currentTime = currentDateTime.toLocalTime();
            }

            // Check if we need to move to next day
            if (currentTime.plusHours(executionTime).isAfter(SYSTEM_END_TIME)) {
                currentDateTime = currentDateTime.plusDays(1).withHour(SYSTEM_START_TIME.getHour());
                activeQueue.offer(currentTask);
                continue;
            }

            // Create scheduled task with proper date and time
            ScheduledTask scheduledTask = new ScheduledTask(
                    currentTask,
                    currentDateTime.toLocalTime(),
                    currentDateTime.toLocalTime().plusHours(executionTime)
            );
            scheduledTasks.add(scheduledTask);

            // Update remaining duration
            remainingDuration -= executionTime;
            remainingDurations.put(currentTask.getTitle(), remainingDuration);

            // Move time forward
            currentDateTime = currentDateTime.plusHours(executionTime);

            // Check for new arrivals during this time quantum before re-queuing
            LocalDateTime finalCurrentDateTime = currentDateTime;
            while (!pendingQueue.isEmpty() &&
                    !pendingQueue.peek().getArrivalTime().minusMinutes(1).isAfter(finalCurrentDateTime)) {
                Task arrivedTask = pendingQueue.poll();
                activeQueue.offer(arrivedTask);
                remainingDurations.putIfAbsent(arrivedTask.getTitle(), arrivedTask.getDuration());
            }

            // Re-queue if task isn't finished
            if (remainingDuration > 0) {
                activeQueue.offer(currentTask);
            }

            // Check daily hours limit
            int dailyHours = scheduledTasks.stream()
                    .filter(st -> st.getTask().getCreator().equals(currentTask.getCreator()))
                    .filter(st -> st.getStartTime().atDate(finalCurrentDateTime.toLocalDate())
                            .equals(finalCurrentDateTime.toLocalDate()))
                    .mapToInt(st -> (int) java.time.Duration.between(st.getStartTime(),
                            st.getEndTime()).toHours())
                    .sum();

            if (dailyHours >= DAILY_USER_WORK_HOURS) {
                currentDateTime = currentDateTime.plusDays(1).withHour(SYSTEM_START_TIME.getHour());
                Queue<Task> tempQueue = new LinkedList<>(activeQueue);
                activeQueue.clear();
                activeQueue.addAll(tempQueue);
            }
        }

        return scheduledTasks;
    }

    private LocalTime findNextAvailableTimeSlot(Map<LocalDate, List<ScheduledTask>> userSchedule, LocalDate day, int duration) {
        List<ScheduledTask> tasksForDay = userSchedule.getOrDefault(day, new ArrayList<>());
        tasksForDay.sort(Comparator.comparing(ScheduledTask::getStartTime));

        LocalTime currentTime = SYSTEM_START_TIME;

        for (ScheduledTask task : tasksForDay) {
            if (currentTime.plusHours(duration).isBefore(task.getStartTime())) {
                return currentTime;
            }
            currentTime = task.getEndTime();
        }

        if (currentTime.plusHours(duration).isBefore(SYSTEM_END_TIME)) {
            return currentTime;
        }

        return null;
    }

    private void saveScheduleToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("schedule_output.txt"))) {
            List<ScheduledTaskWithUser> allScheduledTasks = new ArrayList<>();

            for (Map.Entry<String, Map<LocalDate, List<ScheduledTask>>> userEntry : userSchedules.entrySet()) {
                String username = userEntry.getKey();
                for (Map.Entry<LocalDate, List<ScheduledTask>> dateEntry : userEntry.getValue().entrySet()) {
                    LocalDate date = dateEntry.getKey();
                    for (ScheduledTask scheduledTask : dateEntry.getValue()) {
                        allScheduledTasks.add(new ScheduledTaskWithUser(username, date, scheduledTask));
                    }
                }
            }

            allScheduledTasks.sort(Comparator
                    .comparing(ScheduledTaskWithUser::getDate)
                    .thenComparing(scheduledTask -> scheduledTask.getScheduledTask().getStartTime()));

            for (ScheduledTaskWithUser taskWithUser : allScheduledTasks) {
                writer.write(String.format(
                        "Date: %s, User: %s, Task: %s [Start: %s, End: %s, Priority: %d, Duration: %dh]\n",
                        taskWithUser.getDate(),
                        taskWithUser.getUsername(),
                        taskWithUser.getScheduledTask().getTask().getTitle(),
                        taskWithUser.getScheduledTask().getStartTime(),
                        taskWithUser.getScheduledTask().getEndTime(),
                        taskWithUser.getScheduledTask().getTask().getPriority(),
                        taskWithUser.getScheduledTask().getTask().getDuration()
                ));
            }
            System.out.println("Schedule saved to schedule_output.txt");
        } catch (IOException e) {
            System.err.println("Error saving schedule to file: " + e.getMessage());
        }
    }

    public void onTaskChanged() {
        rescheduleAll();
    }
    public List<ScheduledTask> getTasksForDay(LocalDate day) {
        return systemSchedule.getOrDefault(day, Collections.emptyList());
    }

    public void setCalendarView(CalendarView calendarView) {
        this.calendarView = calendarView;
    }
}
