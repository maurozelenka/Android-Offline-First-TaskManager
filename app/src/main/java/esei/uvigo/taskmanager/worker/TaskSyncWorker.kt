package esei.uvigo.taskmanager.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import esei.uvigo.taskmanager.api.RetrofitClient
import esei.uvigo.taskmanager.model.SyncState
import esei.uvigo.taskmanager.persistence.TaskDatabase
import esei.uvigo.taskmanager.persistence.toDomain
import esei.uvigo.taskmanager.persistence.toDto

class TaskSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val taskDao = TaskDatabase.getInstance(applicationContext).taskDao()
        val apiService = RetrofitClient.apiService

        return try {
            val pendingCreate = taskDao.getTasksBySyncState(SyncState.PENDING_CREATE)
            for (entity in pendingCreate) {
                val taskDto = entity.toDomain().toDto()
                val createdTask = apiService.createTask(taskDto)

                val updatedEntity = entity.copy(
                    remoteId = createdTask.id,
                    syncState = SyncState.SYNCED
                )
                taskDao.update(updatedEntity)
                Log.d("TaskSyncWorker", "Created task: ${entity.title}")
            }

            val pendingUpdate = taskDao.getTasksBySyncState(SyncState.PENDING_UPDATE)
            for (entity in pendingUpdate) {
                if (entity.remoteId != null) {
                    val taskDto = entity.toDomain().toDto()
                    apiService.updateTask(entity.remoteId, taskDto)

                    val updatedEntity = entity.copy(syncState = SyncState.SYNCED)
                    taskDao.update(updatedEntity)
                    Log.d("TaskSyncWorker", "Updated task: ${entity.title}")
                }
            }

            val pendingDelete = taskDao.getTasksBySyncState(SyncState.PENDING_DELETE)
            for (entity in pendingDelete) {
                if (entity.remoteId != null) {
                    try {
                        apiService.deleteTask(entity.remoteId)
                    } catch (e: Exception) {
                        Log.e("TaskSyncWorker", "Error deleting remote task", e)
                    }
                }
                taskDao.delete(entity)
                Log.d("TaskSyncWorker", "Deleted task: ${entity.title}")
            }

            Result.success()
        } catch (e: Exception) {
            Log.e("TaskSyncWorker", "Sync failed", e)
            Result.retry()
        }
    }
}