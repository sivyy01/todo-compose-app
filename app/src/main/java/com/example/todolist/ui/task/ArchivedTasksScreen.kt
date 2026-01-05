package com.example.todolist.ui.task

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todolist.data.TaskEntity
import com.example.todolist.viewmodel.TaskListUiState
import com.example.todolist.viewmodel.TaskViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivedTasksScreen(
    viewModel: TaskViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onTaskClick: (TaskEntity) -> Unit
) {
    val uiState by viewModel.archivedTasksUiState.collectAsState()
    val categories by viewModel.allCategories.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Архив") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        when (val state = uiState) {
            TaskListUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            TaskListUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Архив пуст")
                }
            }

            is TaskListUiState.Content -> {
                LazyColumn(
                    contentPadding = paddingValues,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.tasks, key = { it.id }) { task ->
                        val categoryName =
                            categories.firstOrNull { it.id == task.categoryId }?.name ?: "-"

                        ArchivedTaskRow(
                            task = task,
                            categoryName = categoryName,
                            onClick = { onTaskClick(task) },
                            onRestore = {
                                viewModel.unarchiveTask(task)
                                scope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = "Задача восстановлена",
                                        actionLabel = "Отменить",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        viewModel.archiveTask(task)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchivedTaskRow(
    task: TaskEntity,
    categoryName: String,
    onClick: () -> Unit,
    onRestore: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
            ) {
                Text(text = task.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Категория: $categoryName",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Срок: ${
                        task.dueDate?.let {
                            SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(it))
                        } ?: "-"
                    }",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            TextButton(onClick = onRestore) {
                Text("Вернуть")
            }
        }
    }
}
