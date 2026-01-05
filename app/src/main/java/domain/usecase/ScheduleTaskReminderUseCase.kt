package com.example.todolist.domain.usecase

import android.content.Context
import android.util.Log
import androidx.work.*
import com.example.todolist.notifications.TaskReminderWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ScheduleTaskReminderUseCase @Inject constructor(
    @ApplicationContext private val appContext: Context
) {
    private fun workName(taskId: Long) = "task_reminder_$taskId"

    operator fun invoke(taskId: Long, title: String, triggerAt: Long) {
        val delay = triggerAt - System.currentTimeMillis()
        Log.d("Reminder", "schedule taskId=$taskId delay=$delay")

        if (delay <= 0L) {
            cancel(taskId)
            return
        }

        val data = workDataOf(
            TaskReminderWorker.KEY_TASK_ID to taskId,
            TaskReminderWorker.KEY_TASK_TITLE to title
        )

        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(appContext)
            .enqueueUniqueWork(workName(taskId), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(taskId: Long) {
        WorkManager.getInstance(appContext).cancelUniqueWork(workName(taskId))
    }

    fun test10s() {
        invoke(
            taskId = 999_999L,
            title = "Тестовое уведомление",
            triggerAt = System.currentTimeMillis() + 10_000L
        )
    }
}
