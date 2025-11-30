package esei.uvigo.taskmanager.persistence

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import esei.uvigo.taskmanager.model.Task

/**
 * Define como interactuamos con la base de datos.
 */
/*
@Dao
interface TaskDao {


    @Query("SELECT * FROM tasks ORDER BY category, position ASC") 
    fun getAllTasks(): LiveData<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Int): Task?


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task)


    @Update
    suspend fun update(task: Task)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updatePositions(tasks: List<Task>)


    @Delete
    suspend fun delete(task: Task)
}
*/
