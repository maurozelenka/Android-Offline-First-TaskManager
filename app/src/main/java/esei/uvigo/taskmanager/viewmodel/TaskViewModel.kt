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

    private val taskList = mutableListOf<Task>()
    private var currentId = 0

    init {
        taskList.addAll(
            List(20) { i ->
                currentId++
                Task(
                    id = currentId,
                    title = "Tarea $i",
                    description = "Descripción de la tarea $i",
                    dueDate = LocalDate.now().plusDays(i.toLong()),
                    category = if (i % 3 == 0) Category.URGENT else Category.WORK,
                    isDone = i % 2 == 0
                )
            }
        )
        _tasks.value = taskList.toList()
    }


    private fun updateLiveData() {
        _tasks.value = taskList.toList()
    }


    fun getTaskById(id: Int): Task? {
        return taskList.find { it.id == id }
    }

    fun addTask(task: Task) {
        currentId++
        taskList.add(
            task.copy(id = currentId)
        )
        updateLiveData()
    }

    fun updateTask(updated: Task) {
        val index = taskList.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            taskList[index] = updated
            updateLiveData()
        }
    }

    fun markTaskDone(id: Int) {
        val task = getTaskById(id)
        task?.let {
            it.isDone = true
            updateTask(it)
        }
    }

    fun deleteTask(id: Int) {
        taskList.removeAll { it.id == id }
        updateLiveData()
    }
}