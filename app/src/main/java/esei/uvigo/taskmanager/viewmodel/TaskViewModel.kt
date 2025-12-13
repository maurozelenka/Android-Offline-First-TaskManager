package esei.uvigo.taskmanager.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import esei.uvigo.taskmanager.api.RetrofitClient
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.persistence.TaskDatabase
import esei.uvigo.taskmanager.repository.TaskRepository
import esei.uvigo.taskmanager.ui.tasklist.TaskListItem
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    val tasks: LiveData<List<Task>>

    val taskListItems: LiveData<List<TaskListItem>>

    init {
        val taskDao = TaskDatabase.getInstance(application).taskDao()
        val apiService = RetrofitClient.apiService

        val workManager = WorkManager.getInstance(application)

        repository = TaskRepository(taskDao, apiService, workManager)

        tasks = repository.tasks

        taskListItems = tasks.map { list ->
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

        refreshTasks()
    }

    fun refreshTasks() {
        viewModelScope.launch {
            try {
                repository.refreshTasks()
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error refreshing tasks", e)
            }
        }
    }

    fun getTaskById(id: Int): Task? {
        return tasks.value?.find { it.id == id }
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.addTask(task)
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error adding task", e)
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.updateTask(task)
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error updating task", e)
            }
        }
    }

    fun markTaskDone(task: Task) {
        viewModelScope.launch {
            try {
                val updatedTask = task.copy(isDone = true)
                repository.updateTask(updatedTask)
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error marking task done", e)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.deleteTask(task)
            } catch (e: Exception) {
                Log.e("TaskViewModel", "Error deleting task", e)
            }
        }
    }
}