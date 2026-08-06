package com.stickynotes.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.unit.dp
import com.stickynotes.app.drawing.Stroke
import com.stickynotes.app.ui.theme.PenColors
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStrokeStyle

@Composable
fun DrawingPad(
    strokes: List<Stroke>,
    onStrokesChange: (List<Stroke>) -> Unit,
    eraserColor: Int,
    modifier: Modifier = Modifier
) {
    var localStrokes by remember { mutableStateOf(strokes) }
    var currentPoints by remember { mutableStateOf<MutableList<Offset>>(mutableListOf()) }
    var penColor by rememberSaveable { mutableStateOf(PenColors[0].toArgb()) }
    var penWidth by rememberSaveable { mutableStateOf(6f) }
    var eraser by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(strokes) { localStrokes = strokes }

    fun commit(next: List<Stroke>) {
        localStrokes = next
        onStrokesChange(next)
    }

    val activeColor = if (eraser) eraserColor else penColor
    val activeWidth = if (eraser) 30f else penWidth

    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PenColors.forEach { color ->
                val active = !eraser && penColor == color.toArgb()
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (active) 3.dp else 1.dp,
                            color = if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                        .clickable {
                            eraser = false
                            penColor = color.toArgb()
                        }
                )
            }
            FilterChip(
                selected = eraser,
                onClick = { eraser = !eraser },
                label = { Text("Eraser") }
            )
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = { if (localStrokes.isNotEmpty()) commit(localStrokes.dropLast(1)) }
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
            }
            IconButton(onClick = { commit(emptyList()) }) {
                Icon(Icons.Rounded.Clear, contentDescription = "Clear drawing")
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Size", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = penWidth,
                onValueChange = { penWidth = it },
                valueRange = 2f..20f,
                enabled = !eraser,
                modifier = Modifier.weight(1f).padding(start = 12.dp)
            )
        }

        Canvas(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentPoints = mutableListOf(offset)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            currentPoints.add(change.position)
                        },
                        onDragEnd = {
                            if (currentPoints.isNotEmpty()) {
                                commit(
                                    localStrokes + Stroke(activeColor, activeWidth, currentPoints.toList())
                                )
                            }
                            currentPoints = mutableListOf()
                        },
                        onDragCancel = { currentPoints = mutableListOf() }
                    )
                }
        ) {
            localStrokes.forEach { drawStroke(it) }
            if (currentPoints.isNotEmpty()) {
                drawStroke(Stroke(activeColor, activeWidth, currentPoints))
            }
        }
    }
}

private fun DrawScope.drawStroke(s: Stroke) {
    val path = Path()
    s.points.forEachIndexed { index, point ->
        if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    drawPath(
        path = path,
        color = Color(s.color),
        style = DrawStrokeStyle(
            width = s.width,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
