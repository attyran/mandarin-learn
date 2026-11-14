package com.mandarinlearn.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY sortOrder ASC")
    fun observeAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words ORDER BY sortOrder ASC")
    suspend fun getAllWords(): List<WordEntity>

    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    fun observeWordById(wordId: String): Flow<WordEntity?>

    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    suspend fun getWordById(wordId: String): WordEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWordsIgnore(words: List<WordEntity>)

    @Query(
        """
        UPDATE words
        SET hanzi = :hanzi,
            pinyin = :pinyin,
            tonesCsv = :tonesCsv,
            english = :english,
            audioFile = :audioFile,
            sortOrder = :sortOrder
        WHERE id = :wordId
        """
    )
    suspend fun updateWordContent(
        wordId: String,
        hanzi: String,
        pinyin: String,
        tonesCsv: String,
        english: String,
        audioFile: String,
        sortOrder: Int
    )

    @Query("UPDATE words SET isLearned = :isLearned, learnedAt = :learnedAt WHERE id = :wordId")
    suspend fun updateLearnedState(wordId: String, isLearned: Boolean, learnedAt: Long?)
}
