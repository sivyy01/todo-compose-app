package com.example.todolist.notifications

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class TaskReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(KEY_TASK_ID, -1L)
        val title = inputData.getString(KEY_TASK_TITLE).orEmpty()

        Log.d(TAG, "doWork() taskId=$taskId title='$title'")

        if (taskId == -1L || title.isBlank()) {
            Log.w(TAG, "Missing input data -> failure")
            return Result.failure()
        }

        NotificationHelper.showTaskReminder(
            context = applicationContext,
            taskId = taskId,
            title = title
        )

        return Result.success()
    }

    companion object {
        const val TAG = "TaskReminderWorker"
        const val KEY_TASK_ID = "key_task_id"
        const val KEY_TASK_TITLE = "key_task_title"
    }
}
