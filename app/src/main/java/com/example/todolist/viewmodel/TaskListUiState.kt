package com.example.todolist.viewmodel

import com.example.todolist.data.TaskEntity

sealed interface TaskListUiState {
    data object Loading : TaskListUiState
    data object Empty : TaskListUiState
    data class Content(val tasks: List<TaskEntity>) : TaskListUiState
}
