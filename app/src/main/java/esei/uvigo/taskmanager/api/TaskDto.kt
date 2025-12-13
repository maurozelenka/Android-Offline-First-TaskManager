package esei.uvigo.taskmanager.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import esei.uvigo.taskmanager.model.Category
import java.time.LocalDate

@JsonClass(generateAdapter = true)
data class TaskDto(
    @param:Json(name = "_id")
    val id: String? = null,
    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val category: Category?,
    val position: Int = 0,
    val isDone: Boolean = false
)