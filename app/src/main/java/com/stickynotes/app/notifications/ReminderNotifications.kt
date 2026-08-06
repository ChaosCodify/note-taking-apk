package com.stickynotes.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.stickynotes.app.MainActivity
import com.stickynotes.app.R
import com.stickynotes.app.data.Note

object ReminderNotifications {

    const val CHANNEL_ID = "reminders"
    const val EXTRA_NOTE_ID = "com.stickynotes.app.noteId"
    const val ACTION_OPEN_NOTE = "com.stickynotes.app.OPEN_NOTE"
    const val ACTION_DISMISS = "com.stickynotes.app.DISMISS"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_desc)
        }
        manager.createNotificationChannel(channel)
    }

    fun show(context: Context, note: Note) {
        ensureChannel(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val title = note.title.ifBlank {
            note.content.lineSequence().firstOrNull { it.isNotBlank() }?.trim()?.take(42)
                ?: "Sticky note"
        }
        val snippet = note.content.lineSequence().firstOrNull().orEmpty().ifBlank {
            if (note.drawing.isNotBlank()) "You have a drawing note" else "You have a reminder"
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_NOTE
            putExtra(EXTRA_NOTE_ID, note.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            note.id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra(EXTRA_NOTE_ID, note.id)
        }
        val dismissPending = PendingIntent.getBroadcast(
            context,
            note.id.toInt() + 1_000_000,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(snippet)
            .setStyle(NotificationCompat.BigTextStyle().bigText(snippet))
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(0, "Done", dismissPending)
            .build()

        NotificationManagerCompat.from(context).notify(note.id.toInt(), notification)
    }
}
