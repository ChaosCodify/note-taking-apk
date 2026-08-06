package com.stickynotes.app

import android.app.Application
import com.stickynotes.app.data.NotesDatabase
import com.stickynotes.app.data.NotesRepository
import com.stickynotes.app.data.SettingsRepository
import com.stickynotes.app.notifications.ReminderNotifications
import com.stickynotes.app.notifications.ReminderScheduler

class StickNotesApp : Application() {

    val database by lazy { NotesDatabase.get(this) }
    val notesRepository by lazy { NotesRepository(database.noteDao(), database.tagDao()) }
    val settingsRepository by lazy { SettingsRepository(this) }
    val reminderScheduler by lazy { ReminderScheduler(this) }

    override fun onCreate() {
        super.onCreate()
        ReminderNotifications.ensureChannel(this)
    }
}
