package com.example.todolist.ui.task

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todolist.data.TaskEntity
import com.example.todolist.viewmodel.TaskEvent
import com.example.todolist.viewmodel.TaskListUiState
import com.example.todolist.viewmodel.TaskViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    viewModel: TaskViewModel = hiltViewModel(),
    onTaskClick: (TaskEntity) -> Unit,
    onAddTaskClick: () -> Unit,
    onOpenArchive: () -> Unit
) {
    val uiState by viewModel.activeTasksUiState.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val selectedCatId by viewModel.selectedListCategoryId.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Список задач") },
                actions = { TextButton(onClick = onOpenArchive) { Text("Архив") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTaskClick) {
                Icon(Icons.Default.Add, contentDescription = "Добавить задачу")
            }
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
                ) { CircularProgressIndicator() }
            }

            TaskListUiState.Empty -> {
                val emptyText =
                    if (query.isNotBlank() || selectedCatId != null) "Ничего не найдено" else "Нет задач"

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(emptyText)
                        if (query.isNotBlank() || selectedCatId != null) {
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = {
                                viewModel.onEvent(TaskEvent.SearchQueryChanged(""))
                                viewModel.onEvent(TaskEvent.ListCategoryFilterSelected(null))
                            }) { Text("Сбросить") }
                        }
                    }
                }
            }

            is TaskListUiState.Content -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // --- Search ---
                    OutlinedTextField(
                        value = query,
                        onValueChange = { viewModel.onEvent(TaskEvent.SearchQueryChanged(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        singleLine = true,
                        placeholder = { Text("Поиск задач…") },
                        trailingIcon = {
                            if (query.isNotBlank()) {
                                IconButton(onClick = {
                                    viewModel.onEvent(TaskEvent.SearchQueryChanged(""))
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Очистить")
                                }
                            }
                        }
                    )

                    // --- Category filter chips ---
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCatId == null,
                                onClick = { viewModel.onEvent(TaskEvent.ListCategoryFilterSelected(null)) },
                                label = { Text("Все") }
                            )
                        }
                        items(categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCatId == cat.id,
                                onClick = { viewModel.onEvent(TaskEvent.ListCategoryFilterSelected(cat.id)) },
                                label = { Text(cat.name) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // --- List ---
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.tasks, key = { it.id }) { task ->
                            val categoryName =
                                categories.firstOrNull { it.id == task.categoryId }?.name ?: "-"

                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {
                                        viewModel.archiveTask(task)
                                        scope.launch {
                                            val res = snackbarHostState.showSnackbar(
                                                message = "Задача в архиве",
                                                actionLabel = "Отменить",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (res == SnackbarResult.ActionPerformed) {
                                                viewModel.unarchiveTask(task)
                                            }
                                        }
                                        true
                                    } else false
                                }
                            )

                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                enableDismissFromEndToStart = true,

                                // ✅ WOW 1: Animated background (SAFE)
                                backgroundContent = {
                                    val offset = runCatching { dismissState.requireOffset() }.getOrElse { 0f }
                                    val fraction = (abs(offset) / 600f).coerceIn(0f, 1f)

                                    val alpha by animateFloatAsState(
                                        targetValue = fraction,
                                        label = "swipeAlpha"
                                    )
                                    val scale by animateFloatAsState(
                                        targetValue = 0.85f + 0.15f * fraction,
                                        label = "swipeScale"
                                    )

                                    val blended = lerp(
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.primaryContainer,
                                        fraction
                                    )
                                    val bgColor by animateColorAsState(
                                        targetValue = blended,
                                        label = "swipeBg"
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(bgColor)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.graphicsLayer {
                                                this.alpha = alpha
                                                this.scaleX = scale
                                                this.scaleY = scale
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Archive,
                                                contentDescription = null
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("В архив")
                                        }
                                    }
                                }
                            ) {
                                TaskRow(
                                    task = task,
                                    categoryName = categoryName,
                                    onClick = { onTaskClick(task) },
                                    onToggleDone = { viewModel.toggleTaskDone(task) },
                                    onDelete = {
                                        viewModel.deleteTask(task)
                                        scope.launch {
                                            val res = snackbarHostState.showSnackbar(
                                                message = "Задача удалена",
                                                actionLabel = "Отменить",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (res == SnackbarResult.ActionPerformed) {
                                                viewModel.restoreTask(task)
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
    }
}

@Composable
private fun TaskRow(
    task: TaskEntity,
    categoryName: String,
    onClick: () -> Unit,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit
) {
    val isOverdue = remember(task.dueDate, task.isDone) {
        task.dueDate != null &&
                task.dueDate < System.currentTimeMillis() &&
                !task.isDone
    }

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
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onToggleDone() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
                    .padding(start = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isOverdue) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Просрочено",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                    }

                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isOverdue)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                }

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

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить")
            }
        }
    }
}
