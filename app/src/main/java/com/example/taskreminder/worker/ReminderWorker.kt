package com.example.taskreminder.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay

/**
 * WorkManager CoroutineWorker for scheduling task reminders and sending system notifications.
 */
class ReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val taskTitle = inputData.getString(KEY_TASK_TITLE) ?: "Sinkronisasi Berhasil"
        val taskMessage = inputData.getString(KEY_TASK_MESSAGE) ?: "Semua aktivitas berhasil diperbarui."

        // ==========================================
        // SYARAT UAS: Simulasi Sinkronisasi 5 Detik
        // ==========================================
        delay(5000) 

        showNotification(taskTitle, taskMessage)

        return Result.success()
    }

    private fun showNotification(title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Saluran pengingat tugas harian"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Menggunakan ikon bawaan sistem Android agar pasti berhasil di-build
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) 
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    companion object {
        const val CHANNEL_ID = "task_reminder_channel"
        const val CHANNEL_NAME = "Pengingat Tugas"
        const val KEY_TASK_TITLE = "key_task_title"
        const val KEY_TASK_MESSAGE = "key_task_message"
    }
}