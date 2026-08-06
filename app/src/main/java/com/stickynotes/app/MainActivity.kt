package com.stickynotes.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.stickynotes.app.notifications.ReminderNotifications
import com.stickynotes.app.ui.NotesApp

class MainActivity : ComponentActivity() {

    private val pendingNoteId = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingNoteId.value = extractNoteId(intent)
        enableEdgeToEdge()
        setContent {
            NotesApp(
                deepLinkNoteId = pendingNoteId.value,
                onDeepLinkConsumed = { pendingNoteId.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNoteId.value = extractNoteId(intent)
    }

    private fun extractNoteId(intent: Intent): Long? =
        intent.getLongExtra(ReminderNotifications.EXTRA_NOTE_ID, -1L).takeIf { it > 0 }
}
