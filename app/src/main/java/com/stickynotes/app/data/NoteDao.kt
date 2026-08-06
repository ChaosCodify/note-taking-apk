package com.stickynotes.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Transaction
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<NoteWithTags>>

    @Transaction
    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY isPinned DESC, updatedAt DESC")
    fun observeSearch(query: String): Flow<List<NoteWithTags>>

    @Transaction
    @Query("SELECT * FROM notes WHERE id IN (SELECT noteId FROM note_tags WHERE tagName = :tagName) ORDER BY isPinned DESC, updatedAt DESC")
    fun observeByTag(tagName: String): Flow<List<NoteWithTags>>

    @Transaction
    @Query(
        "SELECT * FROM notes WHERE dueDate IS NOT NULL AND dueDate >= :rangeStart AND dueDate < :rangeEnd " +
            "ORDER BY dueDate ASC, updatedAt DESC"
    )
    fun observeByDueRange(rangeStart: Long, rangeEnd: Long): Flow<List<NoteWithTags>>

    @Query("SELECT DISTINCT dueDate FROM notes WHERE dueDate IS NOT NULL")
    fun observeDueDates(): Flow<List<Long?>>

    @Transaction
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteWithTags?

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM notes WHERE reminderAt IS NOT NULL AND reminderAt > :now")
    suspend fun getFutureReminders(now: Long): List<Note>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
