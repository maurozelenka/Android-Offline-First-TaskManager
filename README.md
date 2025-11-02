 # 📱 Mobile Task Manager – Assignment 7

 This repository contains the implementation for **Assignment 8** of the Task Manager App project.

 ## 🎯 Assignment Goal

 Transition the app's architecture from fragment-local logic and manual state management (using TaskRepository and SavedStateHandle) to a centralized, **reactive MVVM pattern**. A shared TaskViewModel now manages all task data as LiveData<List<Task>>, enabling automatic and efficient UI updates across all fragments.

## ✅ Implemented Features

 **`TaskViewModel.kt` (New - Single Source of Truth):**
 - Replaces the TaskRepository singleton as the center of all data logic.
 - It is "scoped" to the Activity (using by activityViewModels()) to be shared by all fragments.
 - Maintains the task list internally as MutableLiveData<List<Task>> and exposes it publicly as LiveData<List<Task>>.
 - Includes all business logic methods: addTask, updateTask, deleteTask, markTaskDone, and getTaskById.

 **`TaskListFragment.kt` (Refactored for LiveData):**
 - All references to TaskRepository and the manual SavedStateHandle listener have been removed.
 - Now gets the shared TaskViewModel instance.
 - Subscribes to viewModel.tasks.observe(viewLifecycleOwner) and submits the new list to the adapter using submitList(). The UI is now fully reactive.

 **`TaskAdapter.kt` (Upgraded):**
 - Refactored from a basic RecyclerView.Adapter to a ListAdapter.
 - Implements a DiffUtil.ItemCallback to automatically calculate list differences, providing efficient updates and animations.
 
 **`TaskFormFragment.kt` (Refactored for ViewModel):**
 - Now uses viewModel.getTaskById(id) to load the task in "Edit" mode.
 - On save, it calls viewModel.addTask(...) or viewModel.updateTask(...) depending on the task's id.
 - All manual result-passing logic (SavedStateHandle.set(...)) has been removed.

 **`TaskDetailFragment.kt` (Refactored for ViewModel & Delete):**
 - Now observes viewModel.tasks to find the task it is displaying. This ensures data is always synchronized (e.g., after an edit).
 - Delete Functionality: A "Delete" button has been added to the menu. It calls viewModel.deleteTask(id).
 - Reactive Deletion: The tasks observer now handles the case where the task becomes null (after being deleted), triggering a popBackStack() to return to the list.

 **`TaskRepository.kt` (Removed):**
 - This singleton object has been deleted. Its responsibilities (in-memory data storage and business logic) have been fully migrated to the new TaskViewModel.


 ## 🚧 Known Issues 

 - Tasks are not persisted (lost when program exits). 

 ## 📝 Notes

 - The focus of this assignment was to refactor the application to a reactive MVVM architecture.
 - All manual fragment-to-fragment communication (like SavedStateHandle) has been replaced by the Shared ViewModel pattern.
 - The ViewModel now acts as the Single Source of Truth (SSOT) for the entire UI layer.

 > This assignment is part of the Mobile Development course at Universidad de Vigo.  
 > See the course syllabus and lab instructions for more details.

 ✅ **Assignment 8 released**