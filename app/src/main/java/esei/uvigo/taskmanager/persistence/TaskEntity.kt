package esei.uvigo.taskmanager.persistence

import androidx.room.Entity
import androidx.room.PrimaryKey
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.SyncState
import java.time.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val remoteId: String? = null,
    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val category: Category?,
    val position: Int = 0,
    val isDone: Boolean = false,

    val syncState: SyncState = SyncState.SYNCED
)