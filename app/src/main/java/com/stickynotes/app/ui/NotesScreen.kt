package com.stickynotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stickynotes.app.data.NoteWithTags
import com.stickynotes.app.data.Tag
import com.stickynotes.app.ui.theme.LocalNotePalette
import com.stickynotes.app.ui.theme.noteBackground
import com.stickynotes.app.ui.theme.onNoteColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    onOpenNote: (Long) -> Unit,
    onNewNote: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val viewModel: NotesViewModel = viewModel(factory = NotesViewModel.Factory)
    val notes by viewModel.notes.collectAsState()
    val tags by viewModel.tags.collectAsState()
    val lastDeleted by viewModel.lastDeleted.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    LaunchedEffect(lastDeleted) {
        val deleted = lastDeleted ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = "Note deleted",
            actionLabel = "Undo",
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) viewModel.restoreLastDeleted()
        viewModel.clearLastDeleted()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNewNote) {
                Icon(Icons.Rounded.Add, contentDescription = "New note")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                }
            }

            OutlinedTextField(
                value = viewModel.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Search notes…") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (viewModel.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (tags.isNotEmpty() || viewModel.selectedTag != null) {
                Spacer(Modifier.height(10.dp))
                TagFilterRow(
                    tags = tags,
                    selectedTag = viewModel.selectedTag,
                    onSelect = viewModel::setTag
                )
            }

            Spacer(Modifier.height(8.dp))

            NotesGrid(
                notes = notes,
                flat = viewModel.query.isNotBlank() || viewModel.selectedTag != null,
                isDark = isDark,
                searching = viewModel.query.isNotBlank(),
                onOpenNote = onOpenNote,
                onDeleteNote = viewModel::deleteNote,
                onNewNote = onNewNote
            )
        }
    }
}

@Composable
private fun TagFilterRow(
    tags: List<Tag>,
    selectedTag: String?,
    onSelect: (String?) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (selectedTag != null) {
            item {
                FilterChip(
                    selected = true,
                    onClick = { onSelect(null) },
                    label = { Text("All") }
                )
            }
        }
        items(tags, key = { it.name }) { tag ->
            FilterChip(
                selected = selectedTag == tag.name,
                onClick = { onSelect(if (selectedTag == tag.name) null else tag.name) },
                label = { Text(tag.name) }
            )
        }
    }
}

@Composable
private fun NotesGrid(
    notes: List<NoteWithTags>,
    flat: Boolean,
    isDark: Boolean,
    searching: Boolean,
    onOpenNote: (Long) -> Unit,
    onDeleteNote: (NoteWithTags) -> Unit,
    onNewNote: () -> Unit
) {
    if (notes.isEmpty()) {
        EmptyState(searching = searching, onNewNote = onNewNote)
        return
    }

    val pinned = notes.filter { it.note.isPinned }
    val unpinned = notes.filter { !it.note.isPinned }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 100.dp, top = 4.dp)
    ) {
        if (flat) {
            items(notes, key = { it.note.id }) { nwt ->
                NoteCard(nwt = nwt, isDark = isDark, onOpen = onOpenNote, onDelete = { onDeleteNote(nwt) })
            }
        } else {
            if (pinned.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeader("Pinned")
                }
                items(pinned, key = { it.note.id }) { nwt ->
                    NoteCard(nwt = nwt, isDark = isDark, onOpen = onOpenNote, onDelete = { onDeleteNote(nwt) })
                }
            }
            if (unpinned.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeader("Notes")
                }
                items(unpinned, key = { it.note.id }) { nwt ->
                    NoteCard(nwt = nwt, isDark = isDark, onOpen = onOpenNote, onDelete = { onDeleteNote(nwt) })
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun NoteCard(
    nwt: NoteWithTags,
    isDark: Boolean,
    onOpen: (Long) -> Unit,
    onDelete: () -> Unit
) {
    val note = nwt.note
    val palette = LocalNotePalette.current
    val index = note.colorIndex % palette.size
    val bg = noteBackground(index, palette)
    val fg = onNoteColor(isDark)
    var menuOpen by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)

    Box(
        Modifier
            .shadow(4.dp, shape)
            .clip(shape)
            .background(bg)
            .clickable { onOpen(note.id) }
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = derivedTitle(note.title, note.content),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = fg.copy(alpha = 0.8f))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            onClick = { menuOpen = false; onOpen(note.id) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = { menuOpen = false; onDelete() },
                            leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) }
                        )
                    }
                }
            }

            if (note.drawing.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Brush,
                        contentDescription = "Has drawing",
                        tint = fg.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = " Handwritten note",
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.7f)
                    )
                }
            }

            if (note.content.isNotBlank()) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = fg.copy(alpha = 0.85f),
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (nwt.tags.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    nwt.tags.take(2).forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = fg.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = tag.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(6.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (note.reminderAt != null) {
                    Icon(
                        Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = fg.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = formatDateTime(note.reminderAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                } else if (note.dueDate != null) {
                    Icon(
                        Icons.Rounded.Event,
                        contentDescription = null,
                        tint = fg.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = formatDate(note.dueDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                if (note.isPinned) {
                    Icon(
                        Icons.Rounded.PushPin,
                        contentDescription = "Pinned",
                        tint = fg.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(searching: Boolean, onNewNote: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Edit,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (searching) "No matching notes" else "No notes yet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (searching) {
                "Try a different search"
            } else {
                "Tap + to create your first sticky note"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!searching) {
            Spacer(Modifier.height(16.dp))
            androidx.compose.material3.FilledTonalButton(onClick = onNewNote) {
                Text("New note")
            }
        }
    }
}

private fun derivedTitle(title: String, content: String): String {
    if (title.isNotBlank()) return title
    val firstLine = content.lineSequence().firstOrNull { it.isNotBlank() }?.trim()
    return firstLine?.take(42) ?: "Untitled"
}

private fun formatDateTime(epoch: Long): String {
    val zdt = Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("MMM d · h:mm a").format(zdt)
}

private fun formatDate(epoch: Long): String {
    val zdt = Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("MMM d").format(zdt)
}
