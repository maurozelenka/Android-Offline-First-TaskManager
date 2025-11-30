package esei.uvigo.taskmanager.api

import esei.uvigo.taskmanager.model.Task
import retrofit2.http.*

interface TaskApiService {
    @GET("tasks")
    suspend fun getTasks(): List<Task>

    @POST("tasks")
    suspend fun createTask(@Body task: Task): Task

    @PUT("tasks/{id}")
    suspend fun updateTask(@Path("id") id: String, @Body task: Task)

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String)
}