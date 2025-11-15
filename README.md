# 📱 Mobile Task Manager – Assignment 9

This repository contains the implementation for **Assignment 9** of the Task Manager App project.

## 🎯 Assignment Goal

Transition the app's architecture from an in-memory ViewModel to a robust, persistent data layer using Room. This assignment refactors the app to delegate all state management to the database, which now acts as the Single Source of Truth (SSOT). Kotlin Coroutines are integrated to ensure all database operations are asynchronous, keeping the UI responsive.

## ✅ Implemented Features

**`Task.kt` (Entity):**
 - The data class is now annotated with @Entity(tableName = "tasks") to define it as a Room database table.
 - The id field is marked with @PrimaryKey(autoGenerate = true) to let Room handle unique ID generation.

**`persistence/ Package` (New Data Layer):**
 - Converters.kt: Created to allow Room to store complex types (LocalDate and Category) by converting them to and from primitive types (Strings) that Room understands.
 - TaskDao.kt: The Data Access Object interface.
 - getAllTasks() now returns LiveData<List<Task>>, allowing the UI to observe changes directly from the database.
 - All write/read operations (insert, update, delete, getTaskById) are marked as suspend fun to be used with coroutines, ensuring they run off the main thread .

**`TaskDatabase.kt`: The abstract database class.**
 - Registers the Task entity and the Converters.
 - Implements a Singleton pattern (getInstance) to ensure only one instance of the database exists in the app .

**`TaskViewModel.kt` (Refactored):**
 - Now inherits from AndroidViewModel to gain access to the Application context (needed to initialize the database).
 - No longer holds state: All internal MutableLiveData and in-memory lists are removed. The ViewModel is now a delegate, not a data source.
 - val tasks is now a simple public property that points directly to dao.getAllTasks().
 - All write methods (addTask, updateTask, deleteTask) use viewModelScope.launch to call the suspend DAO functions asynchronously.
 - getTaskById is now a suspend fun itself to reflect its asynchronous nature.

**`TaskFormFragment.kt` (Refactored):**

 - To load a task for "Edit" mode, it now calls the suspend function viewModel.getTaskById(id) from within a viewLifecycleOwner.lifecycleScope.launch block. This ensures the data is fetched asynchronously without blocking the UI.

## 🚧 Known Issues 

- Data is only persisted locally on the device. It is not synchronized across multiple devices or backed up remotely.

## 📝 Notes

- The Room Database is now the Single Source of Truth (SSOT) for the application.
- The ViewModel acts as an intermediary, processing UI events (like a button click) and translating them into database commands via coroutines.
- The UI (TaskListFragment, TaskDetailFragment) observes LiveData from Room, making the entire data flow reactive from the database to the screen.
- All disk I/O (database operations) are performed off the main thread using coroutines (viewModelScope and lifecycleScope), fulfilling the "Asynchronous programming" requirement from the class slides.

> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.

✅ **Assignment 9 released**  