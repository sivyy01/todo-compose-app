package com.example.todolist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.CategoryEntity
import com.example.todolist.data.TaskEntity
import com.example.todolist.domain.usecase.TaskUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val useCases: TaskUseCases
) : ViewModel() {

    // ✅ UI state (single source of truth)
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()
    // ✅ List filters (UI only)
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedListCategoryId = MutableStateFlow<Long?>(null) // null = Все
    val selectedListCategoryId: StateFlow<Long?> = _selectedListCategoryId.asStateFlow()

    private val _allCategories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    val allCategories: StateFlow<List<CategoryEntity>> = _allCategories.asStateFlow()

    // ✅ NEW: List UI State
    val activeTasksUiState: StateFlow<TaskListUiState> =
        combine(
            useCases.observeActiveTasks(),
            _searchQuery,
            _selectedListCategoryId
        ) { tasks, query, selectedCatId ->

            val sorted = tasks.sortedWith(
                compareBy<TaskEntity> { it.isDone }
                    .thenBy { it.dueDate ?: Long.MAX_VALUE }
            )

            val filtered = sorted
                .asSequence()
                .filter { task ->
                    selectedCatId == null || task.categoryId == selectedCatId
                }
                .filter { task ->
                    query.isBlank() || task.title.contains(query, ignoreCase = true)
                }
                .toList()

            if (filtered.isEmpty()) TaskListUiState.Empty
            else TaskListUiState.Content(filtered)
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = TaskListUiState.Loading
            )


    val archivedTasksUiState: StateFlow<TaskListUiState> =
        useCases.observeArchivedTasks()
            .map { tasks ->
                val sorted = tasks.sortedWith(compareBy { it.dueDate ?: Long.MAX_VALUE })
                if (sorted.isEmpty()) TaskListUiState.Empty
                else TaskListUiState.Content(sorted)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = TaskListUiState.Loading
            )

    private var editingTaskId: Long? = null
    private var loadedTask: TaskEntity? = null

    init {
        viewModelScope.launch {
            useCases.observeCategories().collect { categories ->
                if (categories.isEmpty()) {
                    val default = listOf(
                        CategoryEntity(name = "Работа", color = 0xFFE57373.toInt()),
                        CategoryEntity(name = "Учёба", color = 0xFF64B5F6.toInt()),
                        CategoryEntity(name = "Дом", color = 0xFF81C784.toInt())
                    )
                    default.forEach { useCases.addCategory(it) }
                } else {
                    _allCategories.value = categories
                }
            }
        }
    }

    // ---------- categories ----------
    private fun addCategory(category: CategoryEntity) {
        viewModelScope.launch { useCases.addCategory(category) }
    }

    private fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            useCases.deleteCategory(category)
            val state = _uiState.value
            if (state.selectedCategoryId == category.id) {
                _uiState.value = state.copy(selectedCategoryId = null)
            }
        }
    }

    // ---------- edit ----------
    private fun loadTask(taskId: Long) {
        if (editingTaskId == taskId) return
        editingTaskId = taskId

        viewModelScope.launch {
            val task = useCases.getTaskById(taskId) ?: return@launch
            loadedTask = task

            _uiState.value = TaskUiState(
                taskTitle = task.title,
                selectedCategoryId = task.categoryId,
                dueDate = task.dueDate,
                selectedPriority = task.priority,
                notificationTime = task.notificationTime
            )
        }
    }

    private fun resetForCreate() {
        editingTaskId = null
        loadedTask = null
        _uiState.value = TaskUiState()
    }

    private fun saveTask(onComplete: () -> Unit) {
        val state = _uiState.value
        val title = state.taskTitle.trim()
        val catId = state.selectedCategoryId ?: return

        viewModelScope.launch {
            val task = if (editingTaskId == null) {
                TaskEntity(
                    title = title,
                    categoryId = catId,
                    dueDate = state.dueDate,
                    priority = state.selectedPriority,
                    notificationTime = state.notificationTime
                )
            } else {
                val base = loadedTask ?: return@launch
                base.copy(
                    title = title,
                    categoryId = catId,
                    dueDate = state.dueDate,
                    priority = state.selectedPriority,
                    notificationTime = state.notificationTime
                )
            }

            if (editingTaskId == null) {
                val newId = useCases.createTask(task)
                state.notificationTime?.let { useCases.scheduleReminder(newId, title, it) }
            } else {
                useCases.updateTask(task)
                val id = task.id
                state.notificationTime?.let { useCases.scheduleReminder(id, title, it) }
                    ?: useCases.scheduleReminder.cancel(id)
            }

            resetForCreate()
            onComplete()
        }
    }

    // ---------- list actions ----------
    fun toggleTaskDone(task: TaskEntity) {
        viewModelScope.launch { useCases.updateTask(task.copy(isDone = !task.isDone)) }
    }

    fun archiveTask(task: TaskEntity) {
        viewModelScope.launch { useCases.setArchived(task.id, true) }
    }

    fun unarchiveTask(task: TaskEntity) {
        viewModelScope.launch { useCases.setArchived(task.id, false) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { useCases.deleteTask(task) }
    }

    fun restoreTask(task: TaskEntity) {
        viewModelScope.launch { useCases.createTask(task) }
    }

    fun scheduleTestNotification10s() {
        useCases.scheduleReminder.test10s()
    }

    // ---------- events ----------
    fun onEvent(event: TaskEvent) {
        when (event) {
            is TaskEvent.TitleChanged ->
                _uiState.update { it.copy(taskTitle = event.value) }

            is TaskEvent.CategorySelected ->
                _uiState.update { it.copy(selectedCategoryId = event.categoryId) }

            is TaskEvent.DueDateChanged ->
                _uiState.update { it.copy(dueDate = event.value) }

            is TaskEvent.PriorityChanged ->
                _uiState.update { it.copy(selectedPriority = event.value) }

            is TaskEvent.NotificationTimeChanged ->
                _uiState.update { it.copy(notificationTime = event.value) }

            is TaskEvent.AddCategory ->
                addCategory(event.category)

            is TaskEvent.DeleteCategory ->
                deleteCategory(event.category)

            is TaskEvent.LoadTask ->
                loadTask(event.taskId)

            TaskEvent.ResetForCreate ->
                resetForCreate()

            is TaskEvent.Save ->
                saveTask(event.onComplete)
            is TaskEvent.SearchQueryChanged ->
                _searchQuery.value = event.value

            is TaskEvent.ListCategoryFilterSelected ->
                _selectedListCategoryId.value = event.categoryId

        }
    }
}
