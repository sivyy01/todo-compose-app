package com.example.todolist.viewmodel

import com.example.todolist.data.CategoryEntity
import com.example.todolist.data.TaskPriority

sealed interface TaskEvent {
    // state fields
    data class TitleChanged(val value: String) : TaskEvent
    data class CategorySelected(val categoryId: Long?) : TaskEvent
    data class DueDateChanged(val value: Long?) : TaskEvent
    data class PriorityChanged(val value: TaskPriority) : TaskEvent
    data class NotificationTimeChanged(val value: Long?) : TaskEvent

    // ✅ list filters (NEW)
    data class SearchQueryChanged(val value: String) : TaskEvent
    data class ListCategoryFilterSelected(val categoryId: Long?) : TaskEvent

    // categories actions
    data class AddCategory(val category: CategoryEntity) : TaskEvent
    data class DeleteCategory(val category: CategoryEntity) : TaskEvent

    // edit mode
    data class LoadTask(val taskId: Long) : TaskEvent
    data object ResetForCreate : TaskEvent

    // save
    data class Save(val onComplete: () -> Unit) : TaskEvent
}

