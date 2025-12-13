package esei.uvigo.taskmanager.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.time.LocalDate

@Parcelize
data class Task(
    val id: Int? = null,
    var title: String,
    var description: String,
    var dueDate: LocalDate,
    var category: Category?,
    var position: Int = 0,
    var isDone: Boolean = false
) : Parcelable