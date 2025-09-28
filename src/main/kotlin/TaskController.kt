package org.example

import java.time.LocalDate

class TaskController {
    private val tasks = mutableListOf<Task>()
    private var nextId = 1

    fun addTask(title: String, description: String, dueDate: LocalDate, category: Category): Task {
        val task = Task(
            id = nextId++,
            title = title,
            description = description,
            dueDate = dueDate,
            category = category,
            isDone = false
        )
        tasks.add(task)
        return task
    }


    fun markTaskDone(id: Int): Boolean {
        val task = tasks.find { it.id == id } ?: return false
        task.isDone = true
        return true
    }


    fun getAllTasks() {
        if (tasks.isEmpty()) {
            println("No tasks available.")
            return
        }
        println("=== LIST OF TASKS ===")
        for (task in tasks) {
            val status = if (task.isDone) "Done" else "Pending"
            println("[${task.id}] ${task.title} - $status - ${task.category} - ${task.dueDate.formatShort()}")
        }
    }

    fun filterTasks(completed: Boolean) {
        val filtered = tasks.filter { it.isDone == completed }

        if (filtered.isEmpty()) {
            if (completed) println("No completed tasks.")
            else println("No pending tasks.")
            return
        }

        println("=== ${if (completed) "COMPLETED" else "PENDING"} TASKS ===")
        for (t in filtered) {
            val status = if (t.isDone) "Done" else "Pending"
            println("[${t.id}] ${t.title} - $status - ${t.category} - ${t.dueDate.formatShort()}")
        }
    }

}