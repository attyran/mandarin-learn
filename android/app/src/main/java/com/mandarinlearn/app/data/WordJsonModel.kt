package com.mandarinlearn.app.data

import kotlinx.serialization.Serializable

@Serializable
data class WordJsonEntry(
    val id: String,
    val hanzi: String,
    val pinyin: String,
    val tones: List<Int>,
    val english: String,
    val audio: String
)
