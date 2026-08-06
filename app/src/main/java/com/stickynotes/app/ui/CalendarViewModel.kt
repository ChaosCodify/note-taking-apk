package com.stickynotes.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stickynotes.app.StickNotesApp
import com.stickynotes.app.data.NotesRepository
import com.stickynotes.app.data.NoteWithTags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CalendarViewModel(
    private val repository: NotesRepository
) : ViewModel() {

    fun notesOnDay(dayStart: Long, dayEnd: Long): Flow<List<NoteWithTags>> =
        repository.observeByDueRange(dayStart, dayEnd)

    val dueDates: StateFlow<List<Long?>> = repository.observeDueDates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as StickNotesApp
                CalendarViewModel(app.notesRepository)
            }
        }
    }
}
