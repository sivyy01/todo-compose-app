package com.example.todolist.domain.usecase

import com.example.todolist.data.TaskEntity
import com.example.todolist.domain.TaskRepository
import javax.inject.Inject

class UpdateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: TaskEntity) = repository.updateTask(task)
}
