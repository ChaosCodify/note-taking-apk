package com.stickynotes.app.ui

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stickynotes.app.drawing.StrokeCodec
import com.stickynotes.app.ui.theme.LocalNotePalette
import com.stickynotes.app.ui.theme.noteBackground
import com.stickynotes.app.ui.theme.onNoteColor
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(noteId: Long, initialDueDate: Long?, onBack: () -> Unit) {
    val viewModel: EditorViewModel = viewModel(factory = EditorViewModel.Factory)
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    var drawMode by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDuePicker by remember { mutableStateOf(false) }
    var previewMode by rememberSaveable { mutableStateOf(false) }
    var pendingDate by remember { mutableStateOf<LocalDate?>(null) }
    var editingTag by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(noteId) { viewModel.init(noteId) }
    LaunchedEffect(initialDueDate) {
        if (initialDueDate != null && initialDueDate > 0) {
            viewModel.onDueDateChange(initialDueDate)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) showDatePicker = true
    }

    fun requestReminder() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            showDatePicker = true
        }
    }

    LaunchedEffect(showDatePicker) {
        if (showDatePicker) {
            val now = LocalDate.now()
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    pendingDate = LocalDate.of(year, month, dayOfMonth)
                    showDatePicker = false
                    showTimePicker = true
                },
                now.year,
                now.monthValue - 1,
                now.dayOfMonth
            ).apply {
                datePicker.minDate = System.currentTimeMillis() - 1000L
            }.show()
        }
    }

    LaunchedEffect(showTimePicker) {
        if (showTimePicker) {
            val now = LocalTime.now()
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    val date = pendingDate ?: LocalDate.now()
                    val zdt = date.atTime(LocalTime.of(hour, minute)).atZone(ZoneId.systemDefault())
                    viewModel.setReminder(zdt.toInstant().toEpochMilli())
                    pendingDate = null
                    showTimePicker = false
                },
                now.hour,
                now.minute,
                false
            ).show()
        }
    }

    LaunchedEffect(showDuePicker) {
        if (showDuePicker) {
            val now = LocalDate.now()
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val date = LocalDate.of(year, month, dayOfMonth)
                    val zdt = date.atStartOfDay(ZoneId.systemDefault())
                    viewModel.onDueDateChange(zdt.toInstant().toEpochMilli())
                    showDuePicker = false
                },
                now.year,
                now.monthValue - 1,
                now.dayOfMonth
            ).apply {
                datePicker.minDate = System.currentTimeMillis() - 1000L
            }.show()
        }
    }

    BackHandler(enabled = viewModel.loaded) {
        scope.launch {
            viewModel.saveNowAndAwait()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (viewModel.isNew) "New note" else "Note")
                },
                navigationIcon = {
                    IconButton(onClick = {
                        scope.launch {
                            viewModel.saveNowAndAwait()
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        scope.launch {
                            viewModel.saveNowAndAwait()
                            snackbarHostState.showSnackbar("Saved")
                        }
                    }) {
                        Text("Save")
                    }
                    IconButton(onClick = { drawMode = !drawMode }) {
                        Icon(
                            Icons.Rounded.Brush,
                            contentDescription = "Draw mode",
                            tint = if (drawMode) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    IconButton(onClick = { previewMode = !previewMode }) {
                        Icon(
                            Icons.Rounded.Visibility,
                            contentDescription = "Preview",
                            tint = if (previewMode) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    IconButton(onClick = { viewModel.onPinChange(!viewModel.isPinned) }) {
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = "Pin",
                            tint = if (viewModel.isPinned) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete note")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val palette = LocalNotePalette.current
        val bg = noteBackground(viewModel.colorIndex, palette)
        val fg = onNoteColor(isDark)

        val fieldColors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = MaterialTheme.colorScheme.primary
        )

        val chipColors = FilterChipDefaults.filterChipColors(
            containerColor = fg.copy(alpha = 0.10f),
            labelColor = fg,
            selectedContainerColor = fg.copy(alpha = 0.18f),
            selectedLabelColor = fg
        )

        val assistChipColors = AssistChipDefaults.assistChipColors(
            containerColor = fg.copy(alpha = 0.10f),
            labelColor = fg
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(bg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (!drawMode) {
                if (!previewMode) {
                    MarkdownToolbar(
                        onFormat = { fmt ->
                            val current = viewModel.content
                            val result = applyFormat(current, fmt)
                            viewModel.onContentChange(result)
                        },
                        fg = fg
                    )
                    Spacer(Modifier.height(8.dp))
                }
                if (previewMode) {
                    MarkdownPreview(markdown = viewModel.content, fg = fg, bg = bg)
                } else {
                    TextField(
                        value = viewModel.content,
                        onValueChange = viewModel::onContentChange,
                        placeholder = { Text("Write something…", color = fg.copy(alpha = 0.5f)) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = fg),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 460.dp)
                    )
                }
            } else {
                DrawingPad(
                    strokes = remember(viewModel.drawingText) {
                        StrokeCodec.decode(viewModel.drawingText)
                    },
                    onStrokesChange = { strokes ->
                        viewModel.setDrawing(StrokeCodec.encode(strokes))
                    },
                    eraserColor = bg.toArgb(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Color",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                palette.forEachIndexed { index, color ->
                    val selected = viewModel.colorIndex == index
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) fg else Color.Gray.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .clickable { viewModel.onColorChange(index) }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Tags",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(8.dp))
            if (editingTag) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = viewModel.tagInput,
                        onValueChange = viewModel::onTagInputChange,
                        placeholder = { Text("Tag name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        val name = viewModel.tagInput
                        viewModel.addTag(name)
                        if (name.isNotBlank()) editingTag = false
                    }) {
                        Icon(Icons.Rounded.Done, contentDescription = "Add tag")
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                viewModel.tags.toList().forEach { tag ->
                    InputChip(
                        selected = true,
                        onClick = { },
                        label = { Text(tag, color = fg) },
                        trailingIcon = {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Remove $tag",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { viewModel.removeTag(tag) }
                            )
                        },
                        colors = chipColors
                    )
                }
                if (!editingTag) {
                    AssistChip(
                        onClick = { editingTag = true },
                        label = { Text("+ Tag") },
                        colors = assistChipColors
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Reminder",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = fg.copy(alpha = 0.7f)
                )
                Spacer(Modifier.size(10.dp))
                val reminder = viewModel.reminderAt
                if (reminder != null) {
                    Text(
                        text = formatDateTime(reminder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.setReminder(null) }) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Remove reminder",
                            tint = fg.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    Text(
                        text = "Add reminder",
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg.copy(alpha = 0.6f),
                        modifier = Modifier
                            .clickable { requestReminder() }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Due date",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Event,
                    contentDescription = null,
                    tint = fg.copy(alpha = 0.7f)
                )
                Spacer(Modifier.size(10.dp))
                val due = viewModel.dueDate
                if (due != null) {
                    Text(
                        text = formatDate(due),
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.onDueDateChange(null) }) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Remove due date",
                            tint = fg.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    Text(
                        text = "Add due date",
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg.copy(alpha = 0.6f),
                        modifier = Modifier
                            .clickable { showDuePicker = true }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete note?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteNote()
                    onBack()
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun formatDateTime(epoch: Long): String {
    val zdt = Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("MMM d · h:mm a").format(zdt)
}

private fun formatDate(epoch: Long): String {
    val zdt = Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("EEE, MMM d, yyyy").format(zdt)
}

@Composable
private fun MarkdownToolbar(onFormat: (String) -> Unit, fg: Color) {
    val items = listOf(
        "bold" to Icons.Rounded.FormatBold,
        "italic" to Icons.Rounded.FormatItalic,
        "strike" to Icons.Rounded.FormatStrikethrough,
        "heading" to Icons.Rounded.Title,
        "bullet" to Icons.AutoMirrored.Rounded.FormatListBulleted,
        "number" to Icons.Rounded.FormatListNumbered,
        "quote" to Icons.Rounded.FormatQuote,
        "code" to Icons.Rounded.Code,
        "checklist" to Icons.Rounded.CheckBox,
        "hr" to Icons.Rounded.HorizontalRule
    )
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(fg.copy(alpha = 0.10f))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        items.forEach { (id, icon) ->
            IconButton(onClick = { onFormat(id) }, modifier = Modifier.size(36.dp)) {
                Icon(icon, contentDescription = id, tint = fg.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun MarkdownPreview(markdown: String, fg: Color, bg: Color) {
    if (markdown.isBlank()) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Text("Nothing to preview", color = fg.copy(alpha = 0.5f))
        }
        return
    }
    Column(Modifier.fillMaxWidth()) {
        renderMarkdown(markdown, fg)
    }
}

@Composable
private fun renderMarkdown(markdown: String, fg: Color) {
    var inList = false
    var inCodeBlock = false
    val codeLines = StringBuilder()

    @Composable
    fun flushCode() {
        if (codeLines.isNotEmpty()) {
            Text(
                text = codeLines.toString().trimEnd('\n'),
                style = MaterialTheme.typography.bodySmall,
                color = fg,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(fg.copy(alpha = 0.10f))
                    .padding(10.dp)
            )
            codeLines.clear()
        }
        inCodeBlock = false
    }

    markdown.lines().forEach { rawLine ->
        val line = rawLine.trimEnd()

        if (line.trimStart().startsWith("```")) {
            if (inCodeBlock) {
                flushCode()
            } else {
                inCodeBlock = true
                codeLines.clear()
            }
            return@forEach
        }
        if (inCodeBlock) {
            codeLines.appendLine(line)
            return@forEach
        }

        val trimmed = line.trim()

        if (trimmed.isBlank()) {
            flushCode()
            if (inList) { Spacer(Modifier.height(6.dp)); inList = false }
            return@forEach
        }

        val checkbox = Regex("""^[-*+]\s+\[([ xX])\]\s+(.*)$""").matchEntire(trimmed)
        if (checkbox != null) {
            inList = false
            val checked = checkbox.groupValues[1].lowercase() == "x"
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                    contentDescription = if (checked) "Done" else "Not done",
                    tint = if (checked) fg.copy(alpha = 0.5f) else fg,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = renderInline(checkbox.groupValues[2], fg),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDecoration = if (checked) {
                            androidx.compose.ui.text.style.TextDecoration.LineThrough
                        } else null
                    ),
                    color = if (checked) fg.copy(alpha = 0.5f) else fg
                )
            }
            return@forEach
        }

        val heading = Regex("""^(#{1,3})\s+(.*)$""").matchEntire(trimmed)
        if (heading != null) {
            inList = false
            val level = heading.groupValues[1].length
            val style = when (level) {
                1 -> MaterialTheme.typography.headlineMedium
                2 -> MaterialTheme.typography.headlineSmall
                else -> MaterialTheme.typography.titleLarge
            }
            Text(
                text = renderInline(heading.groupValues[2], fg),
                style = style.copy(fontWeight = FontWeight.Bold, color = fg),
                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
            )
            return@forEach
        }

        val quote = Regex("""^>\s?(.*)$""").matchEntire(trimmed)
        if (quote != null) {
            inList = false
            Row(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .width(3.dp)
                        .height(IntrinsicSize.Min)
                        .background(fg.copy(alpha = 0.6f))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = renderInline(quote.groupValues[1], fg),
                    style = MaterialTheme.typography.bodyMedium.copy(color = fg.copy(alpha = 0.9f)),
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
            return@forEach
        }

        val hr = Regex("""^(-{3,}|\*{3,}|_{3,})$""").matchEntire(trimmed)
        if (hr != null) {
            inList = false
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .height(1.dp)
                    .background(fg.copy(alpha = 0.3f))
            )
            return@forEach
        }

        val listItem = Regex("""^([-*+])\s+(.*)$""").matchEntire(trimmed)
        if (listItem != null) {
            inList = true
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodyMedium,
                    color = fg,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    text = renderInline(listItem.groupValues[2], fg),
                    style = MaterialTheme.typography.bodyMedium,
                    color = fg
                )
            }
            return@forEach
        }

        val ordered = Regex("""^(\d+)\.\s+(.*)$""").matchEntire(trimmed)
        if (ordered != null) {
            inList = true
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "${ordered.groupValues[1]}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = fg.copy(alpha = 0.8f),
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    text = renderInline(ordered.groupValues[2], fg),
                    style = MaterialTheme.typography.bodyMedium,
                    color = fg
                )
            }
            return@forEach
        }

        flushCode()
        if (inList) { Spacer(Modifier.height(6.dp)); inList = false }
        Text(
            text = renderInline(trimmed, fg),
            style = MaterialTheme.typography.bodyLarge,
            color = fg,
            modifier = Modifier.padding(vertical = 2.dp)
        )
    }
    flushCode()
}

private fun renderInline(text: String, fg: Color): androidx.compose.ui.text.AnnotatedString {
    return androidx.compose.ui.text.buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) && text.indexOf("**", i + 2) > i -> {
                    val end = text.indexOf("**", i + 2)
                    withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(inlineRaw(text.substring(i + 2, end)))
                    }
                    i = end + 2
                }
                text.startsWith("`", i) && text.indexOf("`", i + 1) > i -> {
                    val end = text.indexOf("`", i + 1)
                    withStyle(
                        androidx.compose.ui.text.SpanStyle(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            background = fg.copy(alpha = 0.15f)
                        )
                    ) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                }
                text.startsWith("*", i) && text.indexOf("*", i + 1) > i -> {
                    val end = text.indexOf("*", i + 1)
                    withStyle(androidx.compose.ui.text.SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) {
                        append(inlineRaw(text.substring(i + 1, end)))
                    }
                    i = end + 1
                }
                text.startsWith("~~", i) && text.indexOf("~~", i + 2) > i -> {
                    val end = text.indexOf("~~", i + 2)
                    withStyle(
                        androidx.compose.ui.text.SpanStyle(
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                    ) {
                        append(inlineRaw(text.substring(i + 2, end)))
                    }
                    i = end + 2
                }
                else -> {
                    var nextSpecial = text.length
                    listOf("**", "*", "`", "~~").forEach { marker ->
                        val idx = text.indexOf(marker, i)
                        if (idx in i until nextSpecial) nextSpecial = idx
                    }
                    append(text.substring(i, nextSpecial))
                    i = nextSpecial
                }
            }
        }
    }
}

private fun inlineRaw(text: String): String =
    text.replace("\\*", "*").replace("\\`", "`")

private fun applyFormat(current: String, fmt: String): String {
    return when (fmt) {
        "bold" -> wrapSelection(current, "**", "**")
        "italic" -> wrapSelection(current, "*", "*")
        "strike" -> wrapSelection(current, "~~", "~~")
        "code" -> wrapSelection(current, "`", "`")
        "heading" -> linePrefix(current, "# ")
        "bullet" -> linePrefix(current, "- ")
        "number" -> linePrefix(current, "1. ")
        "quote" -> linePrefix(current, "> ")
        "checklist" -> linePrefix(current, "- [ ] ")
        "hr" -> if (current.isBlank()) "---" else current.trimEnd() + "\n\n---"
        else -> current
    }
}

private fun wrapSelection(current: String, open: String, close: String): String {
    val lines = current.lines()
    if (lines.size > 1) {
        val wrapped = lines.joinToString("\n") { line -> "$open$line$close" }
        return wrapped
    }
    val blank = "$open$close"
    if (current.endsWith(blank)) return current
    return "$open$current$close"
}

private fun linePrefix(current: String, prefix: String): String {
    if (current.isBlank()) return prefix
    val result = current.lines().joinToString("\n") { line -> prefix + line }
    return result + "\n"
}
