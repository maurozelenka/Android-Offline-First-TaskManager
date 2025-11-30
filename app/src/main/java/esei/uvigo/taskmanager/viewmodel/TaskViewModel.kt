package esei.uvigo.taskmanager.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import esei.uvigo.taskmanager.api.RetrofitClient
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.ui.tasklist.TaskListItem
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.apiService

    private val _tasks = MutableLiveData<List<Task>>(emptyList())
    val tasks: LiveData<List<Task>> = _tasks

    val taskListItems: LiveData<List<TaskListItem>> = tasks.map { list ->
        if (list.isNullOrEmpty()) {
            emptyList()
        } else {
            list
                .filter { it.category != null }
                .sortedWith(
                    compareBy<Task> { it.category!!.name }
                        .thenBy { it.dueDate }
                )
                .groupBy { it.category!! }
                .flatMap { (category, categoryTasks) ->
                    listOf(TaskListItem.Header(category)) +
                            categoryTasks.map { TaskListItem.TaskItem(it) }
                }
        }
    }

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            try {
                val result = api.getTasks()
                _tasks.value = result
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error loading tasks", e)
            }
        }
    }

    fun getTaskById(id: String): Task? {
        return _tasks.value?.find { it.id == id }
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            try {
                api.createTask(task)
                loadTasks() // Recargamos la lista
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error adding task", e)
            }
        }
    }

    fun updateTask(updated: Task) {
        viewModelScope.launch {
            try {
                updated.id?.let { id ->
                    api.updateTask(id, updated)
                    loadTasks()
                }
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error updating task", e)
            }
        }
    }

    fun markTaskDone(id: String) {
        viewModelScope.launch {
            try {
                val task = _tasks.value?.find { it.id == id }
                task?.let {
                    val updatedTask = it.copy(isDone = true)
                    updatedTask.id?.let { taskId ->
                        api.updateTask(taskId, updatedTask)
                        loadTasks()
                    }
                }
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error marking task done", e)
            }
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            try {
                api.deleteTask(id)
                loadTasks()
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error deleting task", e)
            }
        }
    }
}