package com.example.todolist.domain

import com.example.todolist.data.CategoryEntity
import com.example.todolist.data.TaskEntity
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    suspend fun addTask(task: TaskEntity): Long
    fun allTasks(): Flow<List<TaskEntity>>

    // edit mode
    suspend fun getTaskById(taskId: Long): TaskEntity?

    suspend fun updateTask(task: TaskEntity)
    suspend fun deleteTask(task: TaskEntity)

    fun allCategories(): Flow<List<CategoryEntity>>
    suspend fun addCategory(category: CategoryEntity)
    suspend fun deleteCategory(category: CategoryEntity)

    // ✅ ARCHIVE (NEW)
    fun activeTasks(): Flow<List<TaskEntity>>
    fun archivedTasks(): Flow<List<TaskEntity>>
    suspend fun setArchived(taskId: Long, archived: Boolean)
}
