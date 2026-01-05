package com.example.todolist.ui.task

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todolist.data.CategoryEntity
import com.example.todolist.viewmodel.TaskEvent
import com.example.todolist.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(
    taskId: Long?,
    onBack: () -> Unit,
    onManageCategories: () -> Unit,
    viewModel: TaskViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    // ✅ runtime permission для уведомлений (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* no-op */ }
    )
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // ✅ create vs edit init
    LaunchedEffect(taskId) {
        if (taskId == null || taskId == -1L) {
            viewModel.onEvent(TaskEvent.ResetForCreate)
        } else {
            viewModel.onEvent(TaskEvent.LoadTask(taskId))
        }
    }

    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val title = state.taskTitle
    val selectedCategoryId = state.selectedCategoryId
    val dueDateUtc = state.dueDate
    val notificationTimeUtc = state.notificationTime

    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    val dateFormatterLocal = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }
    val dateTimeFormatterLocal = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    // ✅ DatePickerDialog показываем через LaunchedEffect (без повторов на рекомпозиции)
    LaunchedEffect(showDatePicker) {
        if (!showDatePicker) return@LaunchedEffect

        val todayLocal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val localCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                viewModel.onEvent(TaskEvent.DueDateChanged(localCal.timeInMillis))
                showDatePicker = false
                showTimePicker = true
            },
            todayLocal.get(Calendar.YEAR),
            todayLocal.get(Calendar.MONTH),
            todayLocal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            setOnDismissListener { showDatePicker = false }
        }.show()
    }

    // ✅ TimePickerDialog показываем через LaunchedEffect (без повторов)
    LaunchedEffect(showTimePicker) {
        if (!showTimePicker) return@LaunchedEffect

        val baseMillis = dueDateUtc ?: System.currentTimeMillis()
        val localCal = Calendar.getInstance().apply { timeInMillis = baseMillis }

        TimePickerDialog(
            context,
            { _, hour, minute ->
                localCal.set(Calendar.HOUR_OF_DAY, hour)
                localCal.set(Calendar.MINUTE, minute)
                localCal.set(Calendar.SECOND, 0)
                localCal.set(Calendar.MILLISECOND, 0)
                viewModel.onEvent(TaskEvent.NotificationTimeChanged(localCal.timeInMillis))
                showTimePicker = false
            },
            localCal.get(Calendar.HOUR_OF_DAY),
            localCal.get(Calendar.MINUTE),
            true
        ).apply {
            setOnDismissListener { showTimePicker = false }
        }.show()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(if (taskId == null || taskId == -1L) "Новая задача" else "Редактировать задачу")
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                }
            },
            actions = {
                IconButton(onClick = { showAddCategoryDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить категорию")
                }
                IconButton(onClick = onManageCategories) {
                    Icon(Icons.Default.List, contentDescription = "Категории")
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { viewModel.onEvent(TaskEvent.TitleChanged(it)) },
            label = { Text("Текст задачи") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("Категория", modifier = Modifier.padding(start = 16.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            val selectedCategoryName =
                categories.firstOrNull { it.id == selectedCategoryId }?.name ?: "Выберите категорию"

            OutlinedTextField(
                value = selectedCategoryName,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat.name) },
                        onClick = {
                            viewModel.onEvent(TaskEvent.CategorySelected(cat.id))
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showDatePicker = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(dueDateUtc?.let { dateFormatterLocal.format(Date(it)) } ?: "Выберите дату")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Уведомление: " + (notificationTimeUtc?.let { dateTimeFormatterLocal.format(Date(it)) } ?: "-"),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.scheduleTestNotification10s() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("Тест: уведомление через 10 секунд")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (title.isNotBlank() && selectedCategoryId != null) {
                    viewModel.onEvent(TaskEvent.Save(onBack))
                }
            },
            enabled = title.isNotBlank() && selectedCategoryId != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("Сохранить задачу")
        }
    }

    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Добавить категорию") },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Название категории") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newCategoryName.isNotBlank()) {
                        viewModel.onEvent(
                            TaskEvent.AddCategory(
                                CategoryEntity(
                                    name = newCategoryName,
                                    color = 0xFF81C784.toInt()
                                )
                            )
                        )
                        newCategoryName = ""
                        showAddCategoryDialog = false
                    }
                }) { Text("Добавить") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) { Text("Отмена") }
            }
        )
    }
}
