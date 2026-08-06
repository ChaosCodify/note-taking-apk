package com.stickynotes.app.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val colorIndex: Int = 0,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val reminderAt: Long? = null,
    val dueDate: Long? = null,
    val drawing: String = ""
)

@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey val name: String,
    val colorIndex: Int = 0
)

@Entity(
    tableName = "note_tags",
    primaryKeys = ["noteId", "tagName"],
    indices = [Index(value = ["tagName"])]
)
data class NoteTagCrossRef(
    val noteId: Long,
    val tagName: String
)

data class NoteWithTags(
    @Embedded val note: Note,
    @Relation(
        parentColumn = "id",
        entityColumn = "name",
        associateBy = Junction(
            value = NoteTagCrossRef::class,
            parentColumn = "noteId",
            entityColumn = "tagName"
        )
    )
    val tags: List<Tag>
)
