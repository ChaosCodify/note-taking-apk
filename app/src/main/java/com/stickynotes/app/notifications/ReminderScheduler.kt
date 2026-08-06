package com.stickynotes.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.stickynotes.app.data.Note

class ReminderScheduler(private val context: Context) {

    private val alarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(note: Note) {
        val reminderAt = note.reminderAt ?: return
        val triggerAt = if (reminderAt <= System.currentTimeMillis()) {
            System.currentTimeMillis() + 1000L
        } else {
            reminderAt
        }
        val pending = reminderPendingIntent(note.id)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } else {
            alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAt, 10 * 60 * 1000L, pending)
        }
    }

    fun cancel(noteId: Long) {
        alarmManager.cancel(reminderPendingIntent(noteId))
    }

    fun rescheduleAll(now: Long, notes: List<Note>) {
        notes.forEach { schedule(it) }
    }

    private fun reminderPendingIntent(noteId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_FIRE
            putExtra(ReminderNotifications.EXTRA_NOTE_ID, noteId)
        }
        return PendingIntent.getBroadcast(
            context,
            noteId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
