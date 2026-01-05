package com.example.todolist.domain.usecase

import com.example.todolist.domain.TaskRepository
import javax.inject.Inject

class SetArchivedUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(taskId: Long, archived: Boolean) {
        repository.setArchived(taskId, archived)
    }
}
