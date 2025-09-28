# 📱 Mobile Task Manager – Assignment 3

This repository contains the implementation for **Assignment 3** of the Task Manager App project.

## 🎯 Assignment Goal

Refactor the initial CLI task manager into an **object-oriented architecture**, introducing a structured domain model, a controller for task operations, and enums for category management.

## ✅ Implemented Features

- Task class (`Task.kt`) with fields: `id`, `title`, `description`, `dueDate`, `category`, `isDone`.
- Category enum (`Category.kt`) to classify tasks (`WORK`, `PERSONAL`, `URGENT`).
- LocalDate extension (`Extensions.kt`) to format dates as `MM dd`.
- TaskController (`TaskController.kt`) encapsulating all operations:
  - addTask(title, description, dueDate, category): Task
  - markTaskDone(id): Boolean
  - getAllTasks(): List<Task>
  - filterTasks(completed: Boolean): List<Task>
- Main menu (`Main.kt`) for user interaction:
  - Add task (with validation for title, due date, and category)
  - List all tasks (showing formatted due date and category)
  - Mark task as done
  - Filter by completed or pending tasks

## 🚧 Known Issues 

- Tasks are not persisted (lost when program exits). 

## 📝 Notes

- Code is modularized into multiple files for clarity:
  - `Task.kt`, `Category.kt`, `Extensions.kt`, `TaskController.kt`, `Main.kt`.

> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.
✅ **Assignment 3 released**