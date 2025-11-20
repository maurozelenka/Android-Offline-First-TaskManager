package esei.uvigo.taskmanager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.persistence.TaskDao
import esei.uvigo.taskmanager.persistence.TaskDatabase
import esei.uvigo.taskmanager.ui.tasklist.TaskListItem
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val dao: TaskDao = TaskDatabase.getInstance(application).taskDao()

    val tasks: LiveData<List<Task>> = dao.getAllTasks()

    val taskListItems: LiveData<List<TaskListItem>> = tasks.map { list ->
        if (list.isNullOrEmpty()) {
            emptyList()
        } else {
            list
                .filter { it.category != null } // Filtramos nulos por seguridad
                .sortedWith(
                    compareBy<Task> { it.category!!.name }
                        .thenBy { it.dueDate }
                )
                .groupBy { it.category!! }
                .flatMap { (category, categoryTasks) ->
                    // Por cada grupo: Cabecera + Tareas
                    listOf(TaskListItem.Header(category)) +
                            categoryTasks.map { TaskListItem.TaskItem(it) }
                }
        }
    }

    suspend fun getTaskById(id: Int): Task? {
        return dao.getTaskById(id)
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            dao.insert(task)
        }
    }

    fun updateTask(updated: Task) {
        viewModelScope.launch {
            dao.update(updated)
        }
    }

    fun markTaskDone(id: Int) {
        viewModelScope.launch {
            val task = dao.getTaskById(id)
            task?.let {
                it.isDone = true
                dao.update(it)
            }
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            val task = dao.getTaskById(id)
            task?.let {
                dao.delete(it)
            }
        }
    }
}