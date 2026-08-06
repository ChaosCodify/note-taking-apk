package com.stickynotes.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stickynotes.app.StickNotesApp
import com.stickynotes.app.data.Note
import com.stickynotes.app.data.NotesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SaveState { IDLE, SAVING, SAVED }

class EditorViewModel(
    private val repository: NotesRepository,
    private val scheduler: com.stickynotes.app.notifications.ReminderScheduler
) : ViewModel() {

    var noteId by mutableStateOf(0L)
        private set
    var content by mutableStateOf("")
        private set
    var colorIndex by mutableStateOf(0)
        private set
    var isPinned by mutableStateOf(false)
        private set
    var reminderAt by mutableStateOf<Long?>(null)
        private set
    var dueDate by mutableStateOf<Long?>(null)
        private set
    var drawingText by mutableStateOf("")
        private set
    var tags by mutableStateOf<Set<String>>(emptySet())
        private set
    var tagInput by mutableStateOf("")
        private set
    var saveState by mutableStateOf(SaveState.IDLE)
        private set

    var loaded by mutableStateOf(false)
        private set
    var isNew by mutableStateOf(true)
        private set

    private var createdAt = System.currentTimeMillis()
    private var saveJob: Job? = null

    fun init(noteId: Long) {
        if (loaded) return
        this.noteId = noteId
        if (noteId <= 0) {
            loaded = true
            isNew = true
            return
        }
        viewModelScope.launch {
            val nwt = repository.getNote(noteId)
            if (nwt != null) {
                val note = nwt.note
                content = note.content
                colorIndex = note.colorIndex
                isPinned = note.isPinned
                reminderAt = note.reminderAt
                dueDate = note.dueDate
                drawingText = note.drawing
                tags = nwt.tags.map { it.name }.toSet()
                createdAt = note.createdAt
                isNew = false
                saveState = SaveState.SAVED
            } else {
                this@EditorViewModel.noteId = 0L
                isNew = true
            }
            loaded = true
        }
    }

    fun onContentChange(value: String) {
        content = value
        scheduleSave()
    }

    fun onColorChange(index: Int) {
        colorIndex = index
        scheduleSave()
    }

    fun onPinChange(value: Boolean) {
        isPinned = value
        scheduleSave()
    }

    fun setReminder(value: Long?) {
        reminderAt = value
        scheduleSave()
    }

    fun onDueDateChange(value: Long?) {
        dueDate = value
        scheduleSave()
    }

    fun setDrawing(text: String) {
        drawingText = text
        scheduleSave()
    }

    fun addTag(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            tags = tags + trimmed
            tagInput = ""
            scheduleSave()
        }
    }

    fun removeTag(name: String) {
        tags = tags - name
        scheduleSave()
    }

    fun onTagInputChange(value: String) {
        tagInput = value
    }

    suspend fun saveNowAndAwait() {
        if (!loaded) return
        saveJob?.cancel()
        persist()
    }

    fun deleteNote() {
        viewModelScope.launch {
            if (noteId > 0) {
                scheduler.cancel(noteId)
                repository.deleteNoteById(noteId)
            }
        }
    }

    private fun scheduleSave() {
        if (!loaded) return
        saveState = SaveState.SAVING
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(400)
            persist()
        }
    }

    private suspend fun persist() {
        val id = if (noteId > 0) noteId else 0L
        val isEmptyNewNote = id == 0L &&
            content.isBlank() &&
            drawingText.isBlank() &&
            tags.isEmpty() &&
            !isPinned &&
            reminderAt == null &&
            dueDate == null
        if (isEmptyNewNote) {
            saveState = SaveState.SAVED
            return
        }
        val note = Note(
            id = id,
            title = "",
            content = content,
            colorIndex = colorIndex,
            isPinned = isPinned,
            createdAt = createdAt,
            updatedAt = System.currentTimeMillis(),
            reminderAt = reminderAt,
            dueDate = dueDate,
            drawing = drawingText
        )
        val savedId = repository.saveNote(note, tags)
        if (id == 0L) noteId = savedId
        if (savedId > 0) {
            if (note.reminderAt != null) {
                scheduler.schedule(note.copy(id = savedId))
            } else {
                scheduler.cancel(savedId)
            }
        }
        saveState = SaveState.SAVED
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as StickNotesApp
                EditorViewModel(app.notesRepository, app.reminderScheduler)
            }
        }
    }
}
