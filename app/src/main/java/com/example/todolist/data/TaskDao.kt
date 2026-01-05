// TaskDao.kt
package com.example.todolist.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun removeTask(task: TaskEntity)

    @Query("SELECT * FROM tasks")
    fun getAllTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isArchived = 0")
    fun getActiveTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isArchived = 1")
    fun getArchivedTasksFlow(): Flow<List<TaskEntity>>

    @Query("UPDATE tasks SET isArchived = :archived WHERE id = :taskId")
    suspend fun setArchived(taskId: Long, archived: Boolean)

    @Query("SELECT * FROM tasks WHERE categoryId = :categoryId")
    fun getTasksByCategoryFlow(categoryId: Long): Flow<List<TaskEntity>>

    // ✅ NEW: load single task for полноценного редактирования
    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Long): TaskEntity?
}
