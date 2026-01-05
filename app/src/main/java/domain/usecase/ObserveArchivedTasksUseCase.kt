package com.example.todolist.domain.usecase

import com.example.todolist.data.TaskEntity
import com.example.todolist.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveArchivedTasksUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(): Flow<List<TaskEntity>> = repository.archivedTasks()
}
