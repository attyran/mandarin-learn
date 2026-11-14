package com.mandarinlearn.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class WordRepository(
    private val wordDao: WordDao,
    private val appContext: Context
) {
    private val json = Json { ignoreUnknownKeys = true }

    val allWords: Flow<List<WordEntity>> = wordDao.observeAllWords()

    fun observeWord(wordId: String): Flow<WordEntity?> = wordDao.observeWordById(wordId)

    /**
     * Seeds Room from bundled assets/words.json on launch using OnConflictStrategy.IGNORE
     * so existing user progress (isLearned, learnedAt) is never overwritten (AC-1.1, AC-1.2).
     */
    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        val rawJson = appContext.assets.open("words.json").bufferedReader().use { it.readText() }
        val entries = json.decodeFromString<List<WordJsonEntry>>(rawJson)
        val entities = entries.mapIndexed { index, entry ->
            WordEntity(
                id = entry.id,
                hanzi = entry.hanzi,
                pinyin = entry.pinyin,
                tonesCsv = entry.tones.joinToString(","),
                english = entry.english,
                audioFile = entry.audio,
                isLearned = false,
                learnedAt = null,
                sortOrder = index
            )
        }
        wordDao.insertWordsIgnore(entities)
        entities.forEach { entity ->
            wordDao.updateWordContent(
                wordId = entity.id,
                hanzi = entity.hanzi,
                pinyin = entity.pinyin,
                tonesCsv = entity.tonesCsv,
                english = entity.english,
                audioFile = entity.audioFile,
                sortOrder = entity.sortOrder
            )
        }
    }

    suspend fun setWordLearned(wordId: String, isLearned: Boolean) = withContext(Dispatchers.IO) {
        val timestamp = if (isLearned) System.currentTimeMillis() else null
        wordDao.updateLearnedState(wordId = wordId, isLearned = isLearned, learnedAt = timestamp)
    }
}
