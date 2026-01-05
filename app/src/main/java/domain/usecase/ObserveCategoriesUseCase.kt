package com.example.todolist.domain.usecase

import com.example.todolist.data.CategoryEntity
import com.example.todolist.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCategoriesUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(): Flow<List<CategoryEntity>> = repository.allCategories()
}
