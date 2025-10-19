# 📱 Mobile Task Manager – Assignment 6

This repository contains the implementation for **Assignment 6** of the Task Manager App project.

## 🎯 Assignment Goal

Refactor the application from a single-activity layout to a **modern multi-fragment architecture**. The primary focus is on setting up the project’s navigation infrastructure using Android’s Navigation Component, passing data safely between screens with SafeArgs, and applying Data Binding to declaratively display task data in the fragments.

## ✅ Implemented Features

- Project Structure:
  - The project was refactored to use a "Package by Feature" architecture:
       - The `model` package holds data classes (`Task`, `Category`) 
       - The `ui` package contains all UI-related code, including the host `MainActivity` and sub-packages for each feature (`tasklist`, `taskdetail`, `taskform`).

- **Main Activity (`MainActivity.kt`)**:
  - The app’s theme is set to NoActionBar.
  - Serves as a simple host for fragments.
  - Sets the MaterialToolbar (binding.toolbar) as the app’s official action bar.
  - Retrieves the NavController from the NavHostFragment.
  - Connects the NavController to the action bar using `setupActionBarWithNavController` to automatically handle the title and the Up button.
  - Implements `onSupportNavigateUp` to manage Up button clicks through navController.navigateUp.

- **Task List Fragment (`TaskListFragment.kt`)**:
  - Displays the task list.
  - Generates a static list of 100 dummy Task objects.
  - Initializes the `RecyclerView` with a `LinearLayoutManager` and attaches the `TaskAdapter`.
  - Implements a click listener lambda for the adapter.
  - On item click, uses `SafeArgs` (TaskListFragmentDirections) to navigate to `TaskDetailFragment`, passing the selected Task object.
  - Enables the options menu with setHasOptionsMenu(true).
  - Inflates and handles clicks for the "Add" menu item, navigating to `TaskFormFragment`.

- **Task Detail Fragment (`TaskDetailFragment.kt`)**:
  - Displays detailed information about a single task.
  - Uses by navArgs() to safely receive the selectedTask argument.
  - In onViewCreated, binds the received selectedTask to the task variable in the layout.

- **Task Form Fragment (`TaskFormFragment.kt`)**:
  - Placeholder fragment for the "New Task" screen.
  - Inflates the `fragment_task_form.xml` layout.

- **Task Adapter (`TaskAdapter.kt`)**:
  - Constructor accepts a lambda function onTaskClicked: (Task) -> Unit.
  - In onBindViewHolder, sets an onClickListener on each item that calls onTaskClicked(task).
  - TaskViewHolder uses Data Binding to bind the Task object.

- **Task Model (`model/Task.kt`)**:
  - The Task data class is annotated with @Parcelize and implements Parcelable.
  - This allows SafeArgs to pass Task objects between fragments.

- **UI Layouts & Resources (`res/`)**:
  - `activity_main.xml`
    - Removed the RecyclerView.
    - Added a MaterialToolbar (@+id/toolbar).
    - Added a FragmentContainerView (@+id/nav_host_fragment) as the NavHost.
    - The NavHost is constrained below the toolbar and points to the navigation graph.
  - `fragment_task_list.xml`
    - Contains the RecyclerView (@+id/recyclerViewTasks) that displays the task list.
  - `fragment_task_detail.xml`
    - Uses Data Binding (<layout>).
    - Declares a <data> variable task of type esei.uvigo.taskmanager.model.Task.
    - Binds task.title, task.description, task.dueDate, and task.isDone to TextViews.
  - `fragment_task_form.xml`
    - Simple placeholder layout with a TextView.
  - `item_task.xml`
    - (Unchanged)
    - Uses ConstraintLayout for item structure.
    - Includes a <data> tag for the task variable.
    - Binds task.title, task.dueDate, and task.isDone using data binding expressions.
  - `res/menu/task_list_menu.xml`
    - New XML resource defining the "Add" menu item (@+id/action_add_task).
  - `res/navigation/nav_graph.xml`
    - New navigation resource that manages app flow.
    - Sets taskListFragment as the start destination.
    - Includes navigation actions between fragments.
    - Defines the selectedTask argument for taskDetailFragment with type esei.uvigo.taskmanager.model.Task.


## 🚧 Known Issues 

- Tasks are not persisted (lost when program exits). 
- TaskFormFragment is an empty placeholder; no form UI or logic is implemented yet
- The task list is still static and hardcoded in TaskListFragment 

## 📝 Notes

- The primary focus of this assignment was refactoring from a single Activity to a fragment-based architecture.
- The app now correctly uses Navigation Component, SafeArgs, and Data Binding to create a maintainable, multi-screen application.
- Dynamic data and state management are deferred to future assignments.

> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.
✅ **Assignment 6 released**