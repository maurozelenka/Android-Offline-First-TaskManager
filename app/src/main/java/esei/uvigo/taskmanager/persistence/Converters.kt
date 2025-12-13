package esei.uvigo.taskmanager.persistence

import androidx.room.TypeConverter
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.SyncState
import java.time.LocalDate

class Converters {

    @TypeConverter
    fun fromTimestamp(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDate?): String? {
        return date?.toString()
    }

    @TypeConverter
    fun fromCategoryName(value: String?): Category? {
        return value?.let { Category.valueOf(it) }
    }

    @TypeConverter
    fun categoryToName(category: Category?): String? {
        return category?.name
    }

    @TypeConverter
    fun fromSyncState(value: String?): SyncState {
        return value?.let { SyncState.valueOf(it) } ?: SyncState.SYNCED
    }

    @TypeConverter
    fun syncStateToString(state: SyncState): String {
        return state.name
    }
}