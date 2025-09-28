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

        return true
    }

    fun getAllTasks(){

    }

    fun filterTasks(completed: Boolean){

    }
}