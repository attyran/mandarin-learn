package com.mandarinlearn.app.data

import android.content.Context
import androidx.room.withTransaction
import com.mandarinlearn.app.wotd.WotdSelector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDate

class WordRepository(
    private val database: AppDatabase,
    private val appContext: Context
) {
    private val wordDao = database.wordDao()
    private val wotdHistoryDao = database.wotdHistoryDao()
    private val json = Json { ignoreUnknownKeys = true }

    val allWords: Flow<List<WordEntity>> = wordDao.observeAllWords()

    fun observeWord(wordId: String): Flow<WordEntity?> = wordDao.observeWordById(wordId)

    fun observeWotdHistory(): Flow<List<WotdHistoryEntry>> =
        wotdHistoryDao.observeLatestPicks(MAX_HISTORY_PICKS)

    suspend fun getOrSelectWotd(date: LocalDate): WordEntity? = database.withTransaction {
        val epochDay = date.toEpochDay()
        wotdHistoryDao.getWordForDay(epochDay)?.let { return@withTransaction it }

        val word = WotdSelector.selectForDate(wordDao.getAllWords(), date)
            ?: return@withTransaction null
        wotdHistoryDao.insert(WotdHistoryEntity(epochDay, word.id))
        wotdHistoryDao.trimToLatest(MAX_HISTORY_PICKS)
        word
    }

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

    private companion object {
        const val MAX_HISTORY_PICKS = 30
    }
}
