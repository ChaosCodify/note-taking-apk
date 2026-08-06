package com.stickynotes.app.drawing

import androidx.compose.ui.geometry.Offset

data class Stroke(
    val color: Int,
    val width: Float,
    val points: List<Offset>
)

object StrokeCodec {

    private const val STROKE_SEP = "\n"
    private const val FIELD_SEP = ";"
    private const val PAIR_SEP = ","

    fun encode(strokes: List<Stroke>): String = buildString {
        strokes.forEachIndexed { index, stroke ->
            if (index > 0) append(STROKE_SEP)
            append(stroke.color).append(FIELD_SEP).append(stroke.width)
            stroke.points.forEach { p ->
                append(FIELD_SEP).append(p.x).append(PAIR_SEP).append(p.y)
            }
        }
    }

    fun decode(text: String): List<Stroke> {
        if (text.isBlank()) return emptyList()
        val result = mutableListOf<Stroke>()
        text.trim().split(STROKE_SEP).forEach { line ->
            if (line.isBlank()) return@forEach
            val parts = line.split(FIELD_SEP)
            if (parts.size < 3) return@forEach
            val color = parts[0].toIntOrNull() ?: 0xFF000000.toInt()
            val width = parts[1].toFloatOrNull() ?: 6f
            val points = parts.drop(2).mapNotNull { pair ->
                val xy = pair.split(PAIR_SEP)
                if (xy.size == 2) {
                    val x = xy[0].toFloatOrNull()
                    val y = xy[1].toFloatOrNull()
                    if (x != null && y != null) Offset(x, y) else null
                } else null
            }
            if (points.isNotEmpty()) result.add(Stroke(color, width, points))
        }
        return result
    }
}
