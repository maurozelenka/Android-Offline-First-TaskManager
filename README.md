# 📱 Mobile Task Manager – Assignment 4

This repository contains the implementation for **Assignment 4** of the Task Manager App project.

## 🎯 Assignment Goal

Build a minimal **single-activity Android app** that stores tasks in memory, lets users add them and mark them as done, and displays the current list with basic input validation.

## ✅ Implemented Features

- **Task class (`model/Task.kt`)** with fields: `id`, `title`, `description`, `dueDate`, `category`, `isDone`.
- **Category enum (`model/Category.kt`)** to classify tasks (`WORK`, `PERSONAL`, `URGENT`).
- **Main activity (`MainActivity.kt`)** that manages everything in memory:
  - `MutableList<Task>` to store the state and `nextId = 1` for incremental IDs.
  - `addTask(title: String)` creates and adds tasks (`dueDate = LocalDate.now()`, `description = ""`, `category = WORK`).
  - `markTaskDone(id: Int)` marks the corresponding task as done (with validation of numeric ID and existence).
  - Button listeners (`setOnClickListener`) handle user actions for adding a task and marking a task as done.
  - UI update through `updateTaskList()` (displays `[id] title – Done/Pending`).
- **UI layout (`activity_main.xml`)** minimalist:
  - Static title (`TextView`).
  - Task list displayed in a `TextView` inside a `ScrollView`.
  - `EditText` + `Button` to add tasks.
  - Numeric `EditText` (for ID) + `Button` to mark tasks as done.
- **App config (`AndroidManifest.xml`)**:
  - `MainActivity` declared as the **launcher** (main screen) of the app.
  - Added `android:windowSoftInputMode="adjustResize"` to improve keyboard behavior so input fields are not hidden.

## 🚧 Known Issues 

- Tasks are not persisted (lost when program exits). 

## 📝 Notes

- All task management logic is handled directly inside `MainActivity.kt` and the UI is defined in `activity_main.xml`.  
- A `model` package was created to organize domain classes (`Task.kt`, `Category.kt`), keeping them separate from the activity and layout code.

> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.
✅ **Assignment 4 released**