package org.example

import java.time.LocalDate

class TaskController {
    private val tasks = mutableListOf<Task>()
    private var nextId = 1

    fun addTask(title: String, description: String, dueDate: LocalDate, category: Category): Task {
        val task = Task(nextId++, title, description, dueDate, category, false)
        tasks.add(task)
        return task
    }

    fun markTaskDone(id: Int): Boolean {
        val t = tasks.find { it.id == id } ?: return false
        t.isDone = true
        return true
    }

    fun getAllTasks(): List<Task> = tasks.toList()

    fun filterTasks(completed: Boolean): List<Task> = tasks.filter { it.isDone == completed }
}
