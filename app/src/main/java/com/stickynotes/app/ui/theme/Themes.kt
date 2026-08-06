package com.stickynotes.app.ui.theme

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import android.graphics.Color as AndroidColor

data class NoteTheme(
    val id: String,
    val name: String,
    val colors: List<Color>,
    val isDynamic: Boolean = false
)

// ── Seasons (pastel) ──
private val SPRING = listOf("#fce4ec", "#f3e5f5", "#e8eaf6", "#e0f7fa", "#e8f5e9", "#fff3e0")
private val SUMMER = listOf("#fff9c4", "#ffe0b2", "#ffccbc", "#dcedc8", "#b2ebf2", "#f8bbd0")
private val FALL = listOf("#ffe0b2", "#d7ccc8", "#dcedc8", "#f0e6ef", "#ffccbc", "#c5cae9")
private val WINTER = listOf("#e3f2fd", "#eceff1", "#e8eaf6", "#e0f2f1", "#fce4ec", "#f5f5f5")

// ── USA Patriotic Holidays (pastel) ──
private val INDEPENDENCE = listOf("#ffcdd2", "#bbdefb", "#e3f2fd", "#ffe0e0", "#c5cae9", "#ffcdd2")
private val MEMORIAL = listOf("#ffcdd2", "#e3f2fd", "#c5e1a5", "#ffe0e0", "#bbdefb", "#dcedc8")
private val VETERANS = listOf("#ffcdd2", "#bbdefb", "#d7ccc8", "#e3f2fd", "#ffccbc", "#c5cae9")
private val FLAG = listOf("#ffcdd2", "#e3f2fd", "#bbdefb", "#ffe0e0", "#c5cae9", "#ffcdd2")
private val PRESIDENTS = listOf("#e3f2fd", "#d1c4e9", "#bbdefb", "#c5cae9", "#e8eaf6", "#f3e5f5")
private val LABOR = listOf("#dcedc8", "#ffe0b2", "#ffccbc", "#e8f5e9", "#fff3e0", "#c8e6c9")
private val COLUMBUS = listOf("#d7ccc8", "#ffccbc", "#ffe0b2", "#e8eaf6", "#c5cae9", "#f0e6ef")
private val ELECTION = listOf("#e3f2fd", "#ffcdd2", "#c5e1a5", "#bbdefb", "#ffccbc", "#dcedc8")

// ── Other Holidays (pastel) ──
private val VALENTINES = listOf("#fce4ec", "#f8bbd0", "#f48fb1", "#ffcdd2", "#ffe0ec", "#fce4ec")
private val STPATRICKS = listOf("#c8e6c9", "#dcedc8", "#e8f5e9", "#c5e1a5", "#d5f5e3", "#b2dfdb")
private val EASTER = listOf("#e1bee7", "#b3e5fc", "#c8e6c9", "#fff9c4", "#f8bbd0", "#ffccbc")
private val HALLOWEEN = listOf("#ffe0b2", "#d7ccc8", "#e1bee7", "#c8e6c9", "#ffccbc", "#dcedc8")
private val THANKSGIVING = listOf("#d7ccc8", "#ffe0b2", "#ffccbc", "#c5cae9", "#e8eaf6", "#f0e6ef")
private val CHRISTMAS = listOf("#ffcdd2", "#c8e6c9", "#fff9c4", "#ffe0b2", "#bbdefb", "#f8bbd0")
private val NEWYEARS = listOf("#e3f2fd", "#d1c4e9", "#c5cae9", "#bbdefb", "#f3e5f5", "#e8eaf6")

// ── Aesthetic Themes (pastel) ──
private val PASTEL = listOf("#fce4ec", "#e8daef", "#d5f5e3", "#fdebd0", "#d4e6f1", "#fcf3cf")
private val PASTEL_BRIGHT = listOf("#f8bbd0", "#ce93d8", "#90caf9", "#80deea", "#a5d6a7", "#fff59d")
private val OCEAN = listOf("#b3e5fc", "#b2ebf2", "#80deea", "#81d4fa", "#4fc3f7", "#b2dfdb")
private val SUNSET = listOf("#ffccbc", "#ffab91", "#ff8a65", "#f8bbd0", "#f48fb1", "#ce93d8")
private val EARTH = listOf("#d7ccc8", "#bcaaa4", "#a1887f", "#d7ccc8", "#c5cae9", "#e8eaf6")
private val CANDY = listOf("#f8bbd0", "#ce93d8", "#90caf9", "#80deea", "#a5d6a7", "#fff59d")
private val FOREST = listOf("#c8e6c9", "#a5d6a7", "#81c784", "#dcedc8", "#c5e1a5", "#b2dfdb")
private val BERRY = listOf("#f48fb1", "#f06292", "#ec407a", "#ce93d8", "#ba68c8", "#e1bee7")
private val LAVENDER = listOf("#e8eaf6", "#d1c4e9", "#c5cae9", "#b39ddb", "#e1bee7", "#f3e5f5")
private val PEACH = listOf("#ffe0b2", "#ffccbc", "#ffab91", "#ff8a65", "#f8bbd0", "#ffcdd2")
private val MINT = listOf("#e0f2f1", "#b2dfdb", "#80cbc4", "#c8e6c9", "#a5d6a7", "#dcedc8")
private val CORAL = listOf("#ffcdd2", "#ffab91", "#ff8a65", "#ffccbc", "#f48fb1", "#ff80ab")

// Warm amber (the app's original high-contrast low-blue-light palette)
private val WARM = listOf("#F2E3B1", "#F5C9B8", "#F6C49E", "#E4DEAE", "#F2D9AE", "#E8D3D8", "#D3DFC4", "#DCD6C9")
private val WARM_DARK = listOf("#6E5A12", "#7A4332", "#8A4C1F", "#5B6223", "#725530", "#66404F", "#43513A", "#4E463C")

val THEMES: List<NoteTheme> = listOf(
    NoteTheme("dynamic", "Auto (Seasonal)", emptyList(), isDynamic = true),

    NoteTheme("spring", "Spring", toColors(SPRING)),
    NoteTheme("summer", "Summer", toColors(SUMMER)),
    NoteTheme("fall", "Fall", toColors(FALL)),
    NoteTheme("winter", "Winter", toColors(WINTER)),

    NoteTheme("independence", "4th of July", toColors(INDEPENDENCE)),
    NoteTheme("memorial", "Memorial Day", toColors(MEMORIAL)),
    NoteTheme("veterans", "Veterans Day", toColors(VETERANS)),
    NoteTheme("flag", "Flag Day", toColors(FLAG)),
    NoteTheme("presidents", "Presidents' Day", toColors(PRESIDENTS)),
    NoteTheme("labor", "Labor Day", toColors(LABOR)),
    NoteTheme("columbus", "Columbus Day", toColors(COLUMBUS)),
    NoteTheme("election", "Election Day", toColors(ELECTION)),

    NoteTheme("valentines", "Valentine's Day", toColors(VALENTINES)),
    NoteTheme("stpatricks", "St. Patrick's Day", toColors(STPATRICKS)),
    NoteTheme("easter", "Easter", toColors(EASTER)),
    NoteTheme("halloween", "Halloween", toColors(HALLOWEEN)),
    NoteTheme("thanksgiving", "Thanksgiving", toColors(THANKSGIVING)),
    NoteTheme("christmas", "Christmas", toColors(CHRISTMAS)),
    NoteTheme("newyears", "New Year's", toColors(NEWYEARS)),

    NoteTheme("pastel", "Pastel", toColors(PASTEL)),
    NoteTheme("pastel_bright", "Bright Pastel", toColors(PASTEL_BRIGHT)),
    NoteTheme("ocean", "Ocean", toColors(OCEAN)),
    NoteTheme("sunset", "Sunset", toColors(SUNSET)),
    NoteTheme("earth", "Earth", toColors(EARTH)),
    NoteTheme("candy", "Candy", toColors(CANDY)),
    NoteTheme("forest", "Forest", toColors(FOREST)),
    NoteTheme("berry", "Berry", toColors(BERRY)),
    NoteTheme("lavender", "Lavender", toColors(LAVENDER)),
    NoteTheme("peach", "Peach", toColors(PEACH)),
    NoteTheme("mint", "Mint", toColors(MINT)),
    NoteTheme("coral", "Coral", toColors(CORAL)),
    NoteTheme("warm", "Warm Amber", toColors(WARM))
)

private fun toColors(hexes: List<String>): List<Color> =
    hexes.map { Color(AndroidColor.parseColor(it)) }

fun getTheme(id: String): NoteTheme =
    THEMES.firstOrNull { it.id == id } ?: THEMES.first()

fun getDynamicPalette(date: LocalDate): List<Color> {
    val m = date.monthValue
    val d = date.dayOfMonth

    if (m == 1 && d in 1..7) return toColors(NEWYEARS)
    if (m == 1 && d in 15..21) return toColors(PRESIDENTS)
    if (m == 2 && d in 10..14) return toColors(VALENTINES)
    if (m == 2 && d in 15..22) return toColors(PRESIDENTS)
    if (m == 3 && d in 14..18) return toColors(STPATRICKS)
    if (m == 4 && d in 1..7) return toColors(EASTER)
    if (m == 5 && d in 8..14) return toColors(LABOR)
    if (m == 5 && d in 22..31) return toColors(MEMORIAL)
    if (m == 6 && d in 10..18) return toColors(FLAG)
    if (m == 7 && d in 1..7) return toColors(INDEPENDENCE)
    if (m == 9 && d in 1..7) return toColors(LABOR)
    if (m == 10 && d in 8..14) return toColors(COLUMBUS)
    if (m == 11 && d in 1..7) return toColors(VETERANS)
    if (m == 11 && d in 20..30) return toColors(THANKSGIVING)
    if (m == 10 && d in 25..31) return toColors(HALLOWEEN)
    if (m == 12 && d in 20..26) return toColors(CHRISTMAS)

    return when (m) {
        in 3..5 -> toColors(SPRING)
        in 6..8 -> toColors(SUMMER)
        in 9..11 -> toColors(FALL)
        else -> toColors(WINTER)
    }
}

fun resolveLightPalette(themeId: String, date: LocalDate = LocalDate.now()): List<Color> {
    val theme = getTheme(themeId)
    return if (theme.isDynamic) getDynamicPalette(date) else theme.colors
}

fun darkVariant(light: Color): Color {
    val (h, s, l) = rgbToHsl(light)
    val targetLightness = 0.30f
    if (l <= targetLightness) return light
    return Color.hsl(h, s, targetLightness)
}

private fun rgbToHsl(color: Color): Triple<Float, Float, Float> {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val l = (max + min) / 2f
    if (max == min) return Triple(0f, 0f, l)
    val d = max - min
    val s = if (l > 0.5f) d / (2f - max - min) else d / (max + min)
    val h = when (max) {
        r -> ((g - b) / d) + if (g < b) 6f else 0f
        g -> ((b - r) / d) + 2f
        else -> ((r - g) / d) + 4f
    } * 60f
    return Triple(h.coerceIn(0f, 360f), s, l)
}

fun darkPalette(light: List<Color>): List<Color> = light.map(::darkVariant)

fun notePalette(themeId: String, dark: Boolean, date: LocalDate = LocalDate.now()): List<Color> {
    if (themeId == "warm") {
        return if (dark) WARM_DARK.map { Color(AndroidColor.parseColor(it)) } else toColors(WARM)
    }
    val light = resolveLightPalette(themeId, date)
    return if (dark) darkPalette(light) else light
}

fun noteBackground(index: Int, palette: List<Color>): Color =
    palette[index % palette.size]

fun onNoteColor(dark: Boolean): Color =
    if (dark) Color(0xFFFAF5EC) else Color(0xFF1B1916)
