package com.example.todolist.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.todolist.R

object NotificationHelper {

    private const val CHANNEL_ID = "task_reminders"
    private const val CHANNEL_NAME = "Task reminders"

    fun showTaskReminder(
        context: Context,
        taskId: Long,
        title: String
    ) {
        ensureChannel(context)

        // ✅ Диагностика permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                Log.w("NotificationHelper", "POST_NOTIFICATIONS not granted -> notification skipped")
                return
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher) // надёжнее, чем ic_launcher_foreground
            .setContentTitle("Напоминание")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(taskId.toIntSafe(), notification)
            Log.d("NotificationHelper", "notify() called for taskId=$taskId")
        } catch (t: Throwable) {
            Log.e("NotificationHelper", "notify() failed", t)
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)
        Log.d("NotificationHelper", "NotificationChannel created: $CHANNEL_ID")
    }

    private fun Long.toIntSafe(): Int =
        (this % Int.MAX_VALUE).toInt().coerceAtLeast(1)
}
