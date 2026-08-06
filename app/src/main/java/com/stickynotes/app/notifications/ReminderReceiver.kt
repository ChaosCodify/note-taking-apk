package com.stickynotes.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.stickynotes.app.StickNotesApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_FIRE = "com.stickynotes.app.FIRE_REMINDER"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getLongExtra(ReminderNotifications.EXTRA_NOTE_ID, -1L)
        if (noteId <= 0L) return

        when (intent.action) {
            ReminderNotifications.ACTION_DISMISS -> {
                NotificationManagerCompat.from(context).cancel(noteId.toInt())
                (context.applicationContext as StickNotesApp).reminderScheduler.cancel(noteId)
            }
            else -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val app = context.applicationContext as StickNotesApp
                        val note = app.notesRepository.getNoteById(noteId)
                        if (note != null) ReminderNotifications.show(context, note)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
