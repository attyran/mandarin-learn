package com.mandarinlearn.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val id: String,
    val hanzi: String,
    val pinyin: String,
    val tonesCsv: String,
    val english: String,
    val audioFile: String,
    val isLearned: Boolean = false,
    val learnedAt: Long? = null,
    val sortOrder: Int = 0
) {
    val tones: List<Int>
        get() = if (tonesCsv.isBlank()) {
            emptyList()
        } else {
            tonesCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
        }
}
