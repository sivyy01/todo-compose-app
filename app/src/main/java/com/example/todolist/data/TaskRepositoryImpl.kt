package com.example.todolist.data

import com.example.todolist.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao
) : TaskRepository {

    override suspend fun addTask(task: TaskEntity): Long =
        taskDao.addTask(task)

    override fun allTasks(): Flow<List<TaskEntity>> =
        taskDao.getAllTasksFlow()

    override suspend fun getTaskById(taskId: Long): TaskEntity? =
        taskDao.getTaskById(taskId)

    override suspend fun updateTask(task: TaskEntity) =
        taskDao.updateTask(task)

    override suspend fun deleteTask(task: TaskEntity) =
        taskDao.removeTask(task)

    override fun allCategories(): Flow<List<CategoryEntity>> =
        categoryDao.getAllCategories()

    override suspend fun addCategory(category: CategoryEntity) =
        categoryDao.addCategory(category)

    override suspend fun deleteCategory(category: CategoryEntity) =
        categoryDao.deleteCategory(category)

    // ✅ ARCHIVE
    override fun activeTasks(): Flow<List<TaskEntity>> =
        taskDao.getActiveTasksFlow()

    override fun archivedTasks(): Flow<List<TaskEntity>> =
        taskDao.getArchivedTasksFlow()

    override suspend fun setArchived(taskId: Long, archived: Boolean) {
        taskDao.setArchived(taskId, archived)
    }
}
