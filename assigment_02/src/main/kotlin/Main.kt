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