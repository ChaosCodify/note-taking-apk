package com.stickynotes.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.stickynotes.app.StickNotesApp

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val request = OneTimeWorkRequestBuilder<ReminderRescheduleWorker>().build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}

class ReminderRescheduleWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as StickNotesApp
        val now = System.currentTimeMillis()
        val notes = app.notesRepository.getAllFutureReminders(now)
        app.reminderScheduler.rescheduleAll(now, notes)
        return Result.success()
    }
}
