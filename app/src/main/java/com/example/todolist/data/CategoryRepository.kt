package com.example.todolist.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val dao: CategoryDao
) {
    val allCategories: Flow<List<CategoryEntity>> = dao.getAllCategories()

    suspend fun addCategory(category: CategoryEntity) {
        dao.addCategory(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        dao.deleteCategory(category)
    }
}
