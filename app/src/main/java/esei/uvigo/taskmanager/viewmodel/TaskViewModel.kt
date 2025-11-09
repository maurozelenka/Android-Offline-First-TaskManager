package esei.uvigo.taskmanager.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task
import java.time.LocalDate

class TaskViewModel : ViewModel() {

    private val _tasks = MutableLiveData<List<Task>>()
    val tasks: LiveData<List<Task>> = _tasks

    private var currentId = 0

    init {
        val initialTasks = List(20) { i ->
            Task(
                id = i + 1,
                title = "Tarea $i",
                description = "Descripción de la tarea $i",
                dueDate = LocalDate.now().plusDays(i.toLong()),
                category = if (i % 3 == 0) Category.URGENT else Category.WORK,
                isDone = i % 2 == 0
            )
        }

        currentId = initialTasks.maxOfOrNull { it.id } ?: 0

        _tasks.value = initialTasks
    }


    private fun getCurrentList(): List<Task> {
        return _tasks.value ?: emptyList()
    }

    fun getTaskById(id: Int): Task? {
        return getCurrentList().find { it.id == id }
    }

    fun addTask(task: Task) {
        currentId++
        val newList = getCurrentList() + task.copy(id = currentId)
        _tasks.value = newList
    }

    fun updateTask(updated: Task) {
        val newList = getCurrentList().map {
            if (it.id == updated.id) {
                updated
            } else {
                it
            }
        }
        _tasks.value = newList
    }

    fun markTaskDone(id: Int) {
        val newList = getCurrentList().map {
            if (it.id == id) {
                it.copy(isDone = true)
            } else {
                it
            }
        }
        _tasks.value = newList
    }

    fun deleteTask(id: Int) {
        val newList = getCurrentList().filter { it.id != id }
        _tasks.value = newList
    }
}