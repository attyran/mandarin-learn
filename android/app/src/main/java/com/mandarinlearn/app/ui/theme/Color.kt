package com.mandarinlearn.app.ui.theme

import androidx.compose.ui.graphics.Color

// Ink & Paper Palette (from specs/02-tech-spec.md)
val PaperCreamBackground = Color(0xFFFAF6F0)
val PaperCardSurface = Color(0xFFFFFDF9)
val PaperBorder = Color(0xFFE8DFD3)
val PrimaryInk = Color(0xFF1F1C18)
val SecondaryInk = Color(0xFF6B635B)
val VermilionSeal = Color(0xFFC83E2B)

// Mandarin Tone Colors (always paired with tone marks per AC-3.2)
val Tone1Red = Color(0xFFC83E2B)
val Tone2Orange = Color(0xFFD97706)
val Tone3Green = Color(0xFF15803D)
val Tone4Blue = Color(0xFF1D4ED8)
val Tone5NeutralGray = Color(0xFF6B7280)

fun colorForTone(tone: Int): Color = when (tone) {
    1 -> Tone1Red
    2 -> Tone2Orange
    3 -> Tone3Green
    4 -> Tone4Blue
    else -> Tone5NeutralGray
}
