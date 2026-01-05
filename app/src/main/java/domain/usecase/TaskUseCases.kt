package com.example.todolist.domain.usecase

import javax.inject.Inject

class TaskUseCases @Inject constructor(
    val observeTasks: ObserveTasksUseCase,
    val getTaskById: GetTaskByIdUseCase,
    val createTask: CreateTaskUseCase,
    val updateTask: UpdateTaskUseCase,
    val deleteTask: DeleteTaskUseCase,

    val observeCategories: ObserveCategoriesUseCase,
    val addCategory: AddCategoryUseCase,
    val deleteCategory: DeleteCategoryUseCase,

    val scheduleReminder: ScheduleTaskReminderUseCase,

    // ✅ ARCHIVE (NEW)
    val observeActiveTasks: ObserveActiveTasksUseCase,
    val observeArchivedTasks: ObserveArchivedTasksUseCase,
    val setArchived: SetArchivedUseCase
)
