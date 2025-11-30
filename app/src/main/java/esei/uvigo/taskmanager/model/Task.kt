package esei.uvigo.taskmanager.model

import android.os.Parcelable
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize
import java.time.LocalDate

@Parcelize
@JsonClass(generateAdapter = true)
data class Task(
    @Json(name = "_id")
    val id: String? = null,
    var title: String,
    var description: String,
    var dueDate: LocalDate,
    var category: Category?,
    var position: Int = 0,
    var isDone: Boolean = false
) : Parcelable