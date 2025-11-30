package esei.uvigo.taskmanager.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import java.time.LocalDate

@Entity(tableName = "tasks")
@Parcelize
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    var title: String,
    var description: String,
    var dueDate: LocalDate,
    var category: Category?,
    var position: Int = 0,
    @JvmField
    var isDone: Boolean = false
) : Parcelable