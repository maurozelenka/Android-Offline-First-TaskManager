package esei.uvigo.taskmanager.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import esei.uvigo.taskmanager.api.TaskApiService
import esei.uvigo.taskmanager.model.SyncState
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.persistence.TaskDao
import esei.uvigo.taskmanager.persistence.toDomain
import esei.uvigo.taskmanager.persistence.toEntity
import esei.uvigo.taskmanager.worker.TaskSyncWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepository(
    private val taskDao: TaskDao,
    private val apiService: TaskApiService,
    private val workManager: WorkManager
) {

    val tasks: LiveData<List<Task>> = taskDao.getAllTasks().map { entities ->
        entities.map { it.toDomain() }
    }

    /**
     * Lectura: Sigue siendo directa para refrescar la UI al abrir la app.
     * Baja datos de la API y actualiza la BD local.
     */
    suspend fun refreshTasks() {
        withContext(Dispatchers.IO) {
            try {
                val remoteTasks = apiService.getTasks()
                val localTasks = taskDao.getAllTasksSnapshot()

                for (dto in remoteTasks) {
                    val existingEntity = localTasks.find { it.remoteId == dto.id }

                    if (existingEntity != null) {
                        val updatedEntity = dto.toEntity().copy(
                            localId = existingEntity.localId,
                            syncState = SyncState.SYNCED
                        )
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
     * Escritura Offline-First:
     * 1. Guarda en Local marcado como PENDING
     * 2. Llama al WorkManager para sincronizar cuando haya red
     */
    suspend fun addTask(task: Task) {
        withContext(Dispatchers.IO) {
            // Guardamos marcado como PENDING_CREATE
            val entity = task.toEntity().copy(syncState = SyncState.PENDING_CREATE)
            taskDao.insert(entity)

            scheduleSync()
        }
    }

    suspend fun updateTask(task: Task) {
        withContext(Dispatchers.IO) {
            task.id?.let { localId ->
                val existingEntity = taskDao.getTaskById(localId) ?: return@let

                val updatedEntity = task.toEntity().copy(
                    localId = localId,
                    remoteId = existingEntity.remoteId,
                    syncState = SyncState.PENDING_UPDATE
                )
                taskDao.update(updatedEntity)

                scheduleSync()
            }
        }
    }

    suspend fun deleteTask(task: Task) {
        withContext(Dispatchers.IO) {
            task.id?.let { localId ->
                val entity = taskDao.getTaskById(localId) ?: return@let

                val deletedEntity = entity.copy(syncState = SyncState.PENDING_DELETE)
                taskDao.update(deletedEntity)

                scheduleSync()
            }
        }
    }

    /**
     * Programa el Worker para que se ejecute cuando haya internet.
     */
    private fun scheduleSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<TaskSyncWorker>()
            .setConstraints(constraints)
            .build()

        workManager.enqueue(syncRequest)
    }
}