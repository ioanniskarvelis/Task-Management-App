# Task Management App

A simple JavaFX desktop app for managing tasks with basic scheduling and JSON-based persistence.

## Tech stack
- Java 17
- JavaFX (controls)
- Gson (JSON persistence)

## Features
- Create, edit, and delete tasks with:
  - title, description, priority, duration (hours), arrival time, deadline, creator
- User profiles:
  - create profile, login/logout; guest mode supported
- Calendar view with daily schedule visualization
- "My Tasks" window listing your tasks
- Multiple scheduling algorithms:
  - SJN (Shortest Job Next)
  - LLF (Least Laxity First)
  - RR (Round Robin, 1-hour quantum)
- Per-user daily work cap (8 hours/day) respected during scheduling
- Non-overlapping time slot assignment within the system day window (09:00–23:59)
- Persistence to JSON files via Gson (`tasks.json`, `user_profiles.json`)
- Status bar and menu bar controls for common actions
- Exports computed schedule to `schedule_output.txt` for inspection

## Architecture overview
- Entry point: `com.example.taskmanagement.App`
  - Initializes `TaskManager`, `Schedule`, `CalendarView`, `TaskListPane`, and windows (`TaskManagementWindow`, `MyTasksWindow`).
  - Enables the scheduling algorithm selector after login.
- Packages:
  - `components/`: UI building blocks (`MenuBarComponent`, `StatusBar`, `TaskListPane`, `CalendarView`).
  - `views/`: Top-level windows/dialogs for adding tasks and viewing personal tasks.
  - `models/`: Core domain models: `Task`, `ScheduledTask`.
  - `utils/`: Application logic and services:
    - `TaskManager`: in-memory task store + JSON persistence
    - `Schedule`: computes schedules (SJN/LLF/RR), enforces daily caps, saves output
    - `ProfileManager`, `UserManager`, `UserActions`: simple auth/profile flow
    - `LocalDateTimeAdapter`: Gson adapter for `LocalDateTime`
- Modularity: `module-info.java` requires `javafx.controls` and `com.google.gson` and opens `com.example.taskmanagement.models` to Gson for reflection.

## How scheduling works
- Global system day window: 09:00–23:59. Tasks are placed within this window.
- Per-user daily work cap: 8 hours/day.
- Overlap prevention: time slots are found using the first available gap; existing tasks are sorted by start time to avoid overlaps.
- Algorithms:
  - SJN (Shortest Job Next): Picks the shortest available task at each step, respecting arrival times; advances the current time as tasks complete.
  - LLF (Least Laxity First): Computes laxity L = time_to_deadline − remaining_execution_time and schedules the task with minimum laxity at each step.
  - RR (Round Robin): 1-hour time quantum, tasks enter the active queue on/after arrival; respects the daily cap and system day window, rolling to the next day as needed.
- Output: the combined schedule (all users, by date) is also written to `schedule_output.txt`.

## Usage
1. Start the app.
2. (Optional) Create a profile via the menu; then log in.
   - The scheduling algorithm selector becomes enabled after login.
3. Add a task (title, description, duration, arrival time, deadline, priority, creator).
4. Open "My Tasks" to review your items.
5. Choose a scheduling algorithm (SJN/LLF/RR) and the calendar will refresh.
6. Your data is saved to `tasks.json` and `user_profiles.json` automatically.

## Project layout
```
src/
  main/
    java/
      com/example/taskmanagement/...
    resources/
```

## Build & run (Maven)
For a standard Maven setup, `pom.xml` should live at the repository root, next to the `src` directory. If your repo root is the parent of this `src` folder, place `pom.xml` there.

Run the app:
```bash
mvn -q -DskipTests javafx:run
```

Build a jar:
```bash
mvn -q -DskipTests package
```

## Run without Maven
If you prefer manual compilation, ensure JavaFX is on the module path when running. Example (Windows PowerShell), assuming JavaFX SDK extracted to `C:\javafx`:
```powershell
$JFX="C:\\javafx\\lib"
javac --module-path $JFX --add-modules javafx.controls -d out $(Get-ChildItem -Recurse src/main/java/*.java)
java --module-path $JFX --add-modules javafx.controls -cp out com.example.taskmanagement.App
```

## Data files
At runtime the app creates JSON files in the working directory:
- `tasks.json`
- `user_profiles.json`

These are git-ignored.

## Roadmap
- Input validation and better error reporting in dialogs
- Drag-and-drop and in-calendar editing
- Persist data in a platform-appropriate app data directory
- Multi-user views and filtering
- Export/import schedules and tasks (CSV/JSON)
- Packaging (native images or installers per OS)
- Unit tests for scheduling and persistence

## Contributing
- Fork the repo, create a feature branch, and open a PR.
- Keep changes focused; include a brief description and screenshots if UI-related.
- Ensure the project builds with the default Maven profile.

## CI
GitHub Actions builds the project on push/PR to `main` with JDK 17 and Maven.

## License
Licensed under the MIT License — see `LICENSE` in the repository root.

## Notes
- The project does not use FXML or ControlsFX; unused resources and module requirements were removed.
- Gson requires reflective access to model classes; `module-info.java` opens `com.example.taskmanagement.models` to `com.google.gson`.
