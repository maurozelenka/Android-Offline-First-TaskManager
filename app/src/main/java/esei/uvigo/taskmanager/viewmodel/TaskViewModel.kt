package esei.uvigo.taskmanager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.persistence.TaskDao
import esei.uvigo.taskmanager.persistence.TaskDatabase
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val dao: TaskDao
    val tasks: LiveData<List<Task>>

    init {
        val db = TaskDatabase.getInstance(application)
        dao = db.taskDao()
        tasks = dao.getAllTasks()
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