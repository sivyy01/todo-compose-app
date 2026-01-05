package com.example.todolist.viewmodel

import com.example.todolist.data.TaskPriority

data class TaskUiState(
    val taskTitle: String = "",
    val selectedCategoryId: Long? = null,
    val dueDate: Long? = null,
    val selectedPriority: TaskPriority = TaskPriority.MEDIUM,
    val notificationTime: Long? = null
)
