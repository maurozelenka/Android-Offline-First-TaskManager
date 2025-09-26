package org.example

// 1. Define a data representation for tasks:
typealias Task = MutableMap<String, Any>

const val K_ID = "id"
const val K_TITLE = "title"
const val K_ISDONE = "isDone"
const val K_DESCRIPTION = "description"
const val K_DUEDATE = "dueDate"
const val K_CATEGORY = "category"

// 2. Store tasks in a mutable list (global)
val tasks = mutableListOf<Task>()
var idTask = 0

// 4. Functions to implement:
fun addTask() {
    print("Title: ")
    val title = readLine()?.trim().orEmpty()
    if (title.isEmpty()) {
        println("Title cannot be empty."); return
    }

    print("Description: ")
    val description = readLine()?.trim().orEmpty()

    print("Due date (text): ")
    val dueDate = readLine()?.trim().orEmpty()

    print("Category: ")
    val category = readLine()?.trim().orEmpty()

    val task: Task = mutableMapOf(
        K_ID to ++idTask,
        K_TITLE to title,
        K_ISDONE to false,
        K_DESCRIPTION to description,
        K_DUEDATE to dueDate,
        K_CATEGORY to category
    )

    tasks.add(task)
    println("Task added with id=${task[K_ID]}")
}

fun listTasks() {
    if (tasks.isEmpty()) {
        println("No tasks available.")
        return
    }

    println("=== LIST OF TASKS ===")
    for (task in tasks) {
        val id = task[K_ID]
        val title = task[K_TITLE]
        val isDone = task[K_ISDONE] as Boolean
        val status = if (isDone) "Done" else "Pending"
        println("[$id] $title - $status")
    }
}

fun markTaskDone(id: Int) {
    for (task in tasks) {
        val taskId = task[K_ID] as Int
        if (taskId == id) {
            task[K_ISDONE] = true
            println("Task $id marked as done.")
            return
        }
    }
    println("Task with id=$id not found.")
}

fun filterTasks(completed: Boolean) {
    var found = false
    for (task in tasks) {
        val isDone = task[K_ISDONE] as Boolean
        if (isDone == completed) {
            val id = task[K_ID]
            val title = task[K_TITLE]
            val status = if (completed) "Done" else "Pending"
            println("[$id] $title - $status")
            found = true
        }
    }
    if (!found) {
        if (completed) println("No completed tasks.")
        else println("No pending tasks.")
    }
}
