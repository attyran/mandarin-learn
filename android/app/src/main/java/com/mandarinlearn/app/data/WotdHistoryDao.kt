package com.mandarinlearn.app.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class WotdHistoryEntry(val epochDay: Long, @Embedded val word: WordEntity)

@Dao
interface WotdHistoryDao {
    @Query(
        """
        SELECT words.* FROM words JOIN wotd_history ON words.id = wotd_history.wordId
        WHERE wotd_history.epochDay = :epochDay
        """
    )
    suspend fun getWordForDay(epochDay: Long): WordEntity?

    @Query(
        """
        SELECT wotd_history.epochDay, words.*
        FROM wotd_history JOIN words ON words.id = wotd_history.wordId
        ORDER BY wotd_history.epochDay DESC
        LIMIT :limit
        """
    )
    fun observeLatestPicks(limit: Int): Flow<List<WotdHistoryEntry>>

    @Insert
    suspend fun insert(pick: WotdHistoryEntity)

    @Query(
        """
        DELETE FROM wotd_history WHERE epochDay IN (
            SELECT epochDay FROM wotd_history ORDER BY epochDay DESC LIMIT -1 OFFSET :keep
        )
        """
    )
    suspend fun trimToLatest(keep: Int)
}
