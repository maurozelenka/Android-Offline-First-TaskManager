# 📱 Mobile Task Manager – Assignment 10

This repository contains the implementation for **Assignment 10** of the Task Manager App project.

## 🎯 Assignment Goal

Enhance the user experience by introducing a rich, interactive UI. This assignment focuses on grouping tasks by category using section headers, implementing gesture-based actions (swipe-to-delete, swipe-to-complete, drag-and-drop), and applying conditional styling. The architecture evolves to handle heterogeneous data types within a single RecyclerView while maintaining clean MVVM separation.

## ✅ Implemented Features

**`TaskListItem.kt` (Heterogeneous Data Model):**
- Introduced a Sealed Class TaskListItem to represent two distinct types of list entries:
- Header: Represents a category title (e.g., "WORK").
- TaskItem: Wraps the actual Task object.

**`TaskViewModel.kt` (Data Transformation):**
- Implements a reactive data transformation pipeline.
- Uses LiveData.map (replacing the deprecated Transformations.map) to observe the raw List<Task> from Room.
- Automatically sorts tasks, groups them by category, and inserts Header items into the stream, exposing a LiveData<List<TaskListItem>> to the UI.

**`TaskAdapter.kt`(Advanced RecyclerView):**
- Refactored to inherit from ListAdapter<TaskListItem, ViewHolder> for efficient diffing.
- Implements getItemViewType() to render different layouts for headers (item_header.xml) and tasks (item_task.xml).
- Manages two distinct ViewHolders: HeaderViewHolder (static text) and TaskViewHolder (interactive task card).

**Interactive Gestures (ItemTouchHelper in TaskListFragment):**
- Swipe Left ⬅️: Deletes the task (calls viewModel.deleteTask).
- Swipe Right ➡️: Marks the task as completed (calls viewModel.markTaskDone).
- Drag & Drop ⇅: Allows reordering tasks visually.
- Smart Rules:
  - Headers are locked: Neither swiping nor dragging is allowed on category headers.
  - Conditional Swipe: If a task is already completed, the "Swipe Right" action is disabled to prevent redundant updates.
  - Restricted Reorder: Tasks can only be dragged within their own category group.

**Visual Polish & Styling:**
- Dynamic Backgrounds: Implemented onChildDraw to paint a Red background (with trash icon) when swiping left and a Green background (with check icon) when swiping right.
- Conditional Formatting: Completed tasks display their title and date in a dimmed gray color (@color/text_dim) using Data Binding expressions in XML.

## 🚧 Known Issues 

- Transient Reordering: The drag-and-drop reordering is purely visual and currently not persisted in the Room database. The original sort order (Category + Date) restores upon app restart.

## 📝 Notes

- The ViewModel remains the Single Source of Truth for the list structure; the Fragment simply observes and submits the pre-calculated list.
- ListAdapter with DiffUtil ensures that list updates (like deleting a task) are animated smoothly.
- The implementation strictly separates concerns: The Adapter handles how items look, the Fragment handles gestures, and the ViewModel handles data logic.

> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.

✅ **Assignment 10 released**  