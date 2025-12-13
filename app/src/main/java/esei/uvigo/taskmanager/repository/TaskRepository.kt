package esei.uvigo.taskmanager.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import esei.uvigo.taskmanager.api.TaskApiService
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.persistence.TaskDao
import esei.uvigo.taskmanager.persistence.toDomain
import esei.uvigo.taskmanager.persistence.toDto
import esei.uvigo.taskmanager.persistence.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepository(private val taskDao: TaskDao, private val apiService: TaskApiService) {

    val tasks: LiveData<List<Task>> = taskDao.getAllTasks().map { entities ->
        entities.map { it.toDomain() }
    }

    /**
     * Sincroniza: Baja datos de la API y actualiza la BD local inteligentemente.
     * Intenta mantener los IDs locales estables.
     */
    suspend fun refreshTasks() {
        withContext(Dispatchers.IO) {
            try {
                val remoteTasks = apiService.getTasks()
                val localTasks = taskDao.getAllTasksSnapshot()

                for (dto in remoteTasks) {
                    val existingEntity = localTasks.find { it.remoteId == dto.id }

                    if (existingEntity != null) {
                        val updatedEntity = dto.toEntity().copy(localId = existingEntity.localId)
                        taskDao.update(updatedEntity)
                    } else {
                        taskDao.insert(dto.toEntity())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Añadir: Guarda en Room -> Llama API -> Actualiza Room con ID remoto
     */
    suspend fun addTask(task: Task) {
        withContext(Dispatchers.IO) {
            val entity = task.toEntity()
            val newLocalId = taskDao.insert(entity).toInt()

            try {
                val resultDto = apiService.createTask(task.toDto())

                val updatedEntity = entity.copy(localId = newLocalId, remoteId = resultDto.id)
                taskDao.update(updatedEntity)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun updateTask(task: Task) {
        withContext(Dispatchers.IO) {
            task.id?.let { localId ->
                val existingEntity = taskDao.getTaskById(localId) ?: return@let

                //1. Actualizar Local
                val updatedEntity = task.toEntity().copy(
                    localId = localId,
                    remoteId = existingEntity.remoteId // No perder el remoteId
                )
                taskDao.update(updatedEntity)

                //2. Actualizar Remoto
                existingEntity.remoteId?.let { remoteId ->
                    try {
                        apiService.updateTask(remoteId, task.toDto())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    suspend fun deleteTask(task: Task) {
        withContext(Dispatchers.IO) {
            task.id?.let { localId ->
                val entity = taskDao.getTaskById(localId) ?: return@let

                //1. Borrar Local
                taskDao.delete(entity)

                //2. Borrar Remoto
                entity.remoteId?.let { remoteId ->
                    try {
                        apiService.deleteTask(remoteId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }
}