package com.mandarinlearn.app.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.mandarinlearn.app.ui.theme.colorForTone

data class SyllableTone(
    val syllable: String,
    val tone: Int
)

/**
 * Pairs space-separated tone-marked pinyin syllables with their tone numbers (1..5).
 * Falls back to neutral tone (5) if a tone entry is missing.
 */
fun pairSyllablesWithTones(pinyin: String, tones: List<Int>): List<SyllableTone> {
    val syllables = pinyin.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return syllables.mapIndexed { index, syllable ->
        SyllableTone(
            syllable = syllable,
            tone = tones.getOrElse(index) { 5 }
        )
    }
}

@Composable
fun TonePinyinText(
    pinyin: String,
    tones: List<Int>,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val pairs = pairSyllablesWithTones(pinyin, tones)
    val annotated = buildAnnotatedString {
        pairs.forEachIndexed { index, pair ->
            if (index > 0) append(" ")
            withStyle(SpanStyle(color = colorForTone(pair.tone))) {
                append(pair.syllable)
            }
        }
    }
    Text(
        text = annotated,
        style = style,
        modifier = modifier
    )
}
