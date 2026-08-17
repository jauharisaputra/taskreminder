package com.example.taskreminder.data.local.db

import androidx.lifecycle.LiveData
import androidx.room.*

/**
 * Data Access Object (DAO) for Task table operations.
 */
@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY is_completed ASC, created_at DESC")
    fun getAllTasksLiveData(): LiveData<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY is_completed ASC, created_at DESC")
    suspend fun getAllTasks(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Long): TaskEntity?

    @Query("SELECT COUNT(*) FROM tasks WHERE is_completed = 0")
    fun getPendingCountLiveData(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE is_completed = 1")
    fun getCompletedCountLiveData(): LiveData<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("UPDATE tasks SET is_completed = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskCompletionStatus(taskId: Long, isCompleted: Boolean)
}
