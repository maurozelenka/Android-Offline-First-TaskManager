package org.example

//ID for each task
var idTask = 0

//1. Define a data representation for tasks:
typealias Task = MutableMap<String, Any>

const val K_ID = "id"
const val K_TITLE = "title"
const val K_ISDONE = "isDone"
const val K_DESCRIPTION = "description"
const val K_DUEDATE = "dueDate"
const val K_CATEGORY = "category"

//2. Store tasks in a mutable list:
val tasks = mutableListOf<Task>()

//3. Implement a menu-based CLI:
fun main() {
    while (true) {
        println(
            """
            === TASK MANAGER ===
            1) Add task
            2) List tasks
            3) Mark task as done
            4) Show only completed / pending
            0) Exit
            """.trimIndent()
        )

        print("Choose an option: ")
        val option = readLine()?.toIntOrNull()

        when (option) {
            //1 -> addTask()
            //2 -> listTasks()
            //3 -> markTaskDone()
            //4 -> filterTasks()
            0 -> { println("Bye!"); return }
            else -> println("Option not valid.")
        }
        println()
    }
}

//4. Functions to implement:

fun addTask(){

}

fun listTasks(){

}

fun markTaskDone(id: Int){

}

fun filterTasks(completed: Boolean){

}