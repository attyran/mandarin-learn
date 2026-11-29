package com.mandarinlearn.app

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mandarinlearn.app.data.AppDatabase
import com.mandarinlearn.app.data.WordEntity
import com.mandarinlearn.app.data.WordRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class WotdHistoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val firstWord = WordEntity("ni-hao", "你好", "nǐ hǎo", "3,3", "hello", "ni-hao.m4a")
    private val today = LocalDate.of(2026, 11, 29)

    @Test
    fun publishesThePickWhenSavedAndRetainsTheLatestThirty() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val repository = WordRepository(database, context)
            val secondWord = WordEntity("xie-xie", "謝謝", "xiè xie", "4,5", "thank you", "xie-xie.m4a")
            database.wordDao().insertWordsIgnore(listOf(firstWord, secondWord))

            val emptyHistoryObserved = CompletableDeferred<Unit>()
            val updatedHistory = async {
                repository.observeWotdHistory()
                    .onEach { entries -> if (entries.isEmpty()) emptyHistoryObserved.complete(Unit) }
                    .first { it.isNotEmpty() }
            }
            withTimeout(5_000) { emptyHistoryObserved.await() }

            val original = requireNotNull(repository.getOrSelectWotd(today))
            val newEntry = withTimeout(5_000) { updatedHistory.await() }.single()
            assertEquals(today.toEpochDay(), newEntry.epochDay)
            assertEquals(original.id, newEntry.word.id)

            repository.setWordLearned(original.id, true)
            assertEquals(original.id, repository.getOrSelectWotd(today)?.id)

            for (daysAgo in 35L downTo 1L) {
                repository.getOrSelectWotd(today.minusDays(daysAgo))
            }

            val history = repository.observeWotdHistory().first()
            assertEquals((0L..29L).map { today.minusDays(it).toEpochDay() }, history.map { it.epochDay })
            assertNull(database.wotdHistoryDao().getWordForDay(today.minusDays(30).toEpochDay()))
        } finally {
            database.close()
        }
    }

    @Test
    fun migratingVersionOnePreservesTheLearnedWordAndCreatesAnEmptyHistory() = runBlocking<Unit> {
        val databaseName = "wotd-migration-${UUID.randomUUID()}"
        try {
            context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { legacy ->
                legacy.execSQL(
                    """
                    CREATE TABLE words (
                        id TEXT NOT NULL PRIMARY KEY, hanzi TEXT NOT NULL, pinyin TEXT NOT NULL,
                        tonesCsv TEXT NOT NULL, english TEXT NOT NULL, audioFile TEXT NOT NULL,
                        isLearned INTEGER NOT NULL, learnedAt INTEGER, sortOrder INTEGER NOT NULL
                    )
                    """
                )
                legacy.execSQL(
                    "INSERT INTO words VALUES (?, ?, ?, ?, ?, ?, 1, 123, 0)",
                    arrayOf(
                        firstWord.id, firstWord.hanzi, firstWord.pinyin, firstWord.tonesCsv,
                        firstWord.english, firstWord.audioFile
                    )
                )
                legacy.version = 1
            }

            val database = Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
                .addMigrations(AppDatabase.MIGRATION_1_2)
                .build()
            try {
                val repository = WordRepository(database, context)
                assertEquals(
                    firstWord.copy(isLearned = true, learnedAt = 123L),
                    database.wordDao().getWordById(firstWord.id)
                )
                assertTrue(repository.observeWotdHistory().first().isEmpty())
                assertNotNull(repository.getOrSelectWotd(today))
            } finally {
                database.close()
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }
}
