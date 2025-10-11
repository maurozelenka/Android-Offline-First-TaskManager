# 📱 Mobile Task Manager – Assignment 5

This repository contains the implementation for **Assignment 5** of the Task Manager App project.

## 🎯 Assignment Goal

Refine the Android app's layout by replacing the basic text display with a **RecyclerView**. The goal is to build a clean UI using **ConstraintLayout, a custom Adapter, and Data Binding** to populate the view with a static list of tasks, focusing purely on view structure.

## ✅ Implemented Features

- **Main Activity (`MainActivity.kt`):**
 - Generates a static list of 100 dummy Task objects for display.
 - Initializes the RecyclerView with a LinearLayoutManager.
 - Creates an instance of TaskAdapter and attaches it to the RecyclerView to render the list.
- **Task Adapter (``TaskAdapter.kt`)**
 - Extends RecyclerView.Adapter to connect the task list to the RecyclerView.
 - Implements `onCreateViewHolder` to inflate the item_task.xml layout.
 - Implements `onBindViewHolder` to call the bind method on the TaskViewHolder for each item.
 - Implements `getItemCount` to return the total number of tasks in the list.
 - Contains a `TaskViewHolder` that uses Data Binding to link a Task object to the view.
- **UI Layouts (`res/layout`)**:
 - `activity_main.xml` :
    - Uses ConstraintLayout for a flexible main screen structure.
    - Includes a TextView for the app title.
    - Replaces the old ScrollView with a RecyclerView (recyclerViewTasks) for efficient list display.
 - `item_task.xml` :
    - Uses ConstraintLayout for the structure of a single list item.
    - Includes a <data> tag to declare a task variable of type esei.uvigo.taskmanager.model.Task.
    - Binds task.title and task.dueDate to TextViews using data binding expressions (@{...}).
    - Displays a "✅" conditionally by checking task.isDone in a data binding expression.
- **Gradle:**
  - `app\build.gradle` : The Gradle configuration file was updated to enable Data Binding for the project.
  - `gradle\libs.versions.toml` : The Kotlin version used in the project was changed at kotlin = "2.2.20".


## 🚧 Known Issues 

- Tasks are not persisted (lost when program exits). 
- No User Interaction: This version is focused solely on UI rendering. The logic for adding, editing, or marking tasks as done has been temporarily removed

## 📝 Notes

- The primary focus of this assignment is on the structure and rendering of the UI.
- Task management logic from the previous assignment is not used. The task list is not reactive and does not respond to state changes.

> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.
✅ **Assignment 5 released**