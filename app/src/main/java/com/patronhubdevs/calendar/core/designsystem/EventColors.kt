package com.patronhubdevs.calendar.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** Selectable event colors (ARGB). `null` on an event means "use the theme primary". */
val EventPalette: List<Int> = listOf(
    0xFF1A5FB4.toInt(), // blue
    0xFF006A60.toInt(), // teal
    0xFF2E7D32.toInt(), // green
    0xFFB26A00.toInt(), // amber
    0xFFC2410C.toInt(), // orange
    0xFFBA1A1A.toInt(), // red
    0xFF9C27B0.toInt(), // purple
    0xFF546E7A.toInt(), // slate
)

/** Readable foreground (black or white) for text drawn on [background]. */
fun contentColorFor(background: Color): Color =
    if (background.luminance() > 0.45f) Color(0xFF111111) else Color.White
