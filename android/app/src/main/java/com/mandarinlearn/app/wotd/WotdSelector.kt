package com.mandarinlearn.app.wotd

import com.mandarinlearn.app.data.WordEntity
import java.time.LocalDate
import kotlin.math.abs

object WotdSelector {
    /**
     * Deterministically selects the Word of the Day for [date], prioritizing unlearned words
     * when available and falling back to the full list when all words are learned (AC-4.4).
     */
    fun selectForDate(words: List<WordEntity>, date: LocalDate): WordEntity? {
        if (words.isEmpty()) return null
        val candidates = words.filter { !it.isLearned }.ifEmpty { words }
        val sortedCandidates = candidates.sortedBy { it.sortOrder }
        val index = abs(date.toEpochDay().toInt()) % sortedCandidates.size
        return sortedCandidates[index]
    }
}
