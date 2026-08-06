package com.stickynotes.app.data

import kotlinx.coroutines.flow.Flow

class NotesRepository(
    private val noteDao: NoteDao,
    private val tagDao: TagDao
) {

    fun observeNotes(): Flow<List<NoteWithTags>> = noteDao.observeAll()

    fun observeSearch(query: String): Flow<List<NoteWithTags>> = noteDao.observeSearch(query)

    fun observeByTag(tagName: String): Flow<List<NoteWithTags>> = noteDao.observeByTag(tagName)

    fun observeByDueRange(rangeStart: Long, rangeEnd: Long): Flow<List<NoteWithTags>> =
        noteDao.observeByDueRange(rangeStart, rangeEnd)

    fun observeDueDates(): Flow<List<Long?>> = noteDao.observeDueDates()

    fun observeTags(): Flow<List<Tag>> = tagDao.observeAllTags()

    suspend fun getNote(id: Long): NoteWithTags? = noteDao.getNoteById(id)

    suspend fun getNoteById(id: Long): Note? = noteDao.getById(id)

    suspend fun getAllFutureReminders(now: Long): List<Note> = noteDao.getFutureReminders(now)

    suspend fun saveNote(note: Note, tags: Set<String>): Long {
        val id = if (note.id == 0L) {
            noteDao.insert(note)
        } else {
            noteDao.update(note)
            note.id
        }
        tagDao.clearCrossRefs(id)
        tags.forEach { name ->
            tagDao.insertTag(Tag(name = name, colorIndex = 0))
            tagDao.insertCrossRef(NoteTagCrossRef(noteId = id, tagName = name))
        }
        return id
    }

    suspend fun deleteNote(note: Note) {
        noteDao.delete(note)
        tagDao.clearCrossRefs(note.id)
    }

    suspend fun restoreNote(nwt: NoteWithTags) {
        val note = nwt.note
        noteDao.insert(note.copy(id = if (note.id > 0) note.id else 0L))
        tagDao.clearCrossRefs(note.id)
        nwt.tags.forEach { tag ->
            tagDao.insertTag(tag)
            tagDao.insertCrossRef(NoteTagCrossRef(noteId = note.id, tagName = tag.name))
        }
    }

    suspend fun deleteNoteById(id: Long) {
        noteDao.deleteById(id)
        tagDao.clearCrossRefs(id)
    }

    suspend fun deleteTag(name: String) {
        tagDao.deleteCrossRefsForTag(name)
        tagDao.deleteTag(name)
    }
}
