package com.example.todolist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val isDone: Boolean = false,
    val isArchived: Boolean = false,
    val categoryId: Long? = null,
    val dueDate: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val notificationTime: Long? = null  // <- время уведомления
)

enum class TaskPriority {
    LOW, MEDIUM, HIGH
}
