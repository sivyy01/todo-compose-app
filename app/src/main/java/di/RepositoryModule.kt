package com.example.todolist.di

import com.example.todolist.data.TaskRepositoryImpl
import com.example.todolist.domain.TaskRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideTaskRepository(
        taskDao: com.example.todolist.data.TaskDao,
        categoryDao: com.example.todolist.data.CategoryDao
    ): TaskRepository = TaskRepositoryImpl(taskDao, categoryDao)
}
