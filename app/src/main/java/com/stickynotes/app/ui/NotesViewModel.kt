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
import com.stickynotes.app.data.NoteWithTags
import com.stickynotes.app.data.NotesRepository
import com.stickynotes.app.data.Tag
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class NotesViewModel(
    private val repository: NotesRepository,
    private val scheduler: com.stickynotes.app.notifications.ReminderScheduler
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val tagFlow = MutableStateFlow<String?>(null)

    val notes: StateFlow<List<NoteWithTags>> =
        combine(queryFlow, tagFlow) { query, tag -> query to tag }
            .debounce(250)
            .flatMapLatest { (query, tag) ->
                when {
                    query.isNotBlank() -> repository.observeSearch(query)
                    tag != null -> repository.observeByTag(tag)
                    else -> repository.observeNotes()
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tags: StateFlow<List<Tag>> = repository.observeTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var query by mutableStateOf("")
        private set

    var selectedTag by mutableStateOf<String?>(null)
        private set

    private val _lastDeleted = MutableStateFlow<NoteWithTags?>(null)
    val lastDeleted: StateFlow<NoteWithTags?> = _lastDeleted

    fun onQueryChange(value: String) {
        query = value
        queryFlow.value = value
    }

    fun setTag(value: String?) {
        selectedTag = value
        tagFlow.value = value
    }

    fun deleteNote(nwt: NoteWithTags) {
        viewModelScope.launch {
            scheduler.cancel(nwt.note.id)
            repository.deleteNote(nwt.note)
            _lastDeleted.value = nwt
        }
    }

    fun restoreLastDeleted() {
        val nwt = _lastDeleted.value ?: return
        viewModelScope.launch {
            repository.restoreNote(nwt)
            nwt.note.reminderAt?.let { scheduler.schedule(nwt.note) }
        }
    }

    fun clearLastDeleted() {
        _lastDeleted.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as StickNotesApp
                NotesViewModel(app.notesRepository, app.reminderScheduler)
            }
        }
    }
}
