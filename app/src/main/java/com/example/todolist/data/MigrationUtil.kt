package com.example.todolist.data

import kotlinx.coroutines.flow.first

object MigrationUtil {

    // Добавляем дефолтные категории, если таблица категорий пустая
    suspend fun addDefaultCategoriesIfEmpty(categoryDao: CategoryDao) {
        val currentCategories = categoryDao.getAllCategories().first()
        if (currentCategories.isEmpty()) {
            val defaultCategories = listOf(
                CategoryEntity(name = "Красный", color = 0xFFE57373.toInt()),
                CategoryEntity(name = "Зелёный", color = 0xFF81C784.toInt()),
                CategoryEntity(name = "Синий", color = 0xFF64B5F6.toInt()),
                CategoryEntity(name = "Оранжевый", color = 0xFFFFB74D.toInt()),
                CategoryEntity(name = "Фиолетовый", color = 0xFFBA68C8.toInt())
            )

            // Добавляем категории через DAO
            defaultCategories.forEach { categoryDao.addCategory(it) }
        }
    }

    // Пример удаления категории
    suspend fun removeCategory(categoryDao: CategoryDao, category: CategoryEntity) {
        categoryDao.deleteCategory(category)
    }
}
