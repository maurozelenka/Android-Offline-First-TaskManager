package esei.uvigo.taskmanager.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.time.LocalDate

@Parcelize
data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val category: Category,
    var isDone: Boolean = false
) : Parcelable