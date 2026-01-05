package com.example.todolist.domain.usecase

import com.example.todolist.data.CategoryEntity
import com.example.todolist.domain.TaskRepository
import javax.inject.Inject

class DeleteCategoryUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(category: CategoryEntity) = repository.deleteCategory(category)
}
