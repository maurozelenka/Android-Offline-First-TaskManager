# 📱 Mobile Task Manager – Assignment 7

This repository contains the implementation for **Assignment 7** of the Task Manager App project.

## 🎯 Assignment Goal

Implement a **reusable create/edit task form** that utilizes two-way data binding to connect UI fields directly to the data model. The form must handle logic for both adding new tasks and editing existing ones based on navigation arguments. Data is managed via an in-memory singleton repository, and results are passed back to the previous fragments using SavedStateHandle for immediate UI refreshing.

## ✅ Implemented Features

**Singleton Data Source (`TaskRepository.kt`):**
  - Created as a Kotlin object to act as an in-memory singleton repository.
  - getAllTasks() provides the list of tasks to the UI.
  - saveTask(task) handles the logic to either add (if task.id == 0) or update an existing task.
  - getTaskById(id) allows the detail and form fragments to retrieve a specific task.

**Task List Fragment (`TaskListFragment.kt`):**
  - Now fetches its data from TaskRepository.getAllTasks() instead of a static list.
  - Implements setupResultListener to observe the SavedStateHandle for a "taskUpdated" event.
  - When the event is received, it re-fetches the task list from the repository and notifies the TaskAdapter (notifyDataSetChanged()) to refresh the UI automatically.
  - Resets the toolbar title in onResume to ensure consistency when navigating back.

**Task Detail Fragment (`TaskDetailFragment.kt`):**
  - Enables the options menu with setHasOptionsMenu(true).
  - Inflates task_detail_menu.xml in onCreateOptionsMenu to show the "Edit" button.
  - Handles the action_edit_task click to navigate to TaskFormFragment, passing the current selectedTask.id via SafeArgs.
  - Implements its own SavedStateHandle listener. When it detects the "taskUpdated" event, it re-fetches the task from TaskRepository and updates its own binding.task to ensure data is synchronized immediately after an edit.
  
**Task Form Fragment (`TaskFormFragment.kt`):**
  - Reusable (Add/Edit) Logic: Uses by navArgs() to receive the taskId.
  - If taskId == -1 (default), it creates a new Task with category = null for an empty form (Add Mode).
  - If taskId != -1, it loads the existing Task from TaskRepository.getTaskById(taskId)!!.copy() (Edit Mode).
  - Two-Way Data Binding: Binds the task object to the layout. The title, description, and isDone fields are connected using @={...}, simplifying the save logic.
  - Robust Validation: setupSaveButton now uses a flag (esFormularioValido). It checks title (not blank), category (not null), and dueDate (correct format), displaying all errors to the user simultaneously.
  - Result Passing: On a successful save, it uses findNavController().previousBackStackEntry?.savedStateHandle?.set("taskUpdated", true) to notify both the list and detail fragments to refresh their data.
  - Dropdown Fix: setupCategoryDropdown populates the AutoCompleteTextView using .setText(..., false) to display the current value without filtering the dropdown list.

**Task Model (`model/Task.kt`):**
  - The category property is now nullable (Category?) to support the "empty field" requirement in the form.
  - The @JvmField annotation was added to var isDone to fix a known data binding interoperability bug with Kotlin properties named is....

**UI Layouts & Resources (`res/`):**

`fragment_task_form.xml`:
    - Implemented the full form layout using ScrollView, TextInputLayout, AutoCompleteTextView, and CheckBox.
    - Uses android:text="@={task.title}" and android:checked="@={task.isDone}" for two-way data binding.

`res/menu/task_detail_menu.xml`:
    - New menu resource file defining the "Edit" item (@+id/action_edit_task).

`res/navigation/nav_graph.xml`:
    - Defines the taskId argument for taskFormFragment with android:defaultValue="-1".
    - Adds the action to navigate from taskDetailFragment to taskFormFragment.

`res/values/strings.xml`:
     - Added new strings for the form (e.g., hint_title, hint_category) and edit mode (title_task_edit, action_edit).


## 🚧 Known Issues 

- Tasks are not persisted (lost when program exits). 

## 📝 Notes

- The focus of this assignment was to implement a full CRUD (Create/Update) form using modern Android architecture.
- The app now correctly uses Two-Way Data Binding to simplify form logic.
- A robust fragment-to-fragment communication system (SavedStateHandle) has been implemented to ensure the UI is always synchronized.
- A complex data binding bug (@JvmField) was resolved and robust form validation was implemented.

> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.

✅ **Assignment 7 released**