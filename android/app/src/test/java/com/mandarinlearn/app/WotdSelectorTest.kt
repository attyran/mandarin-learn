package com.mandarinlearn.app

import com.mandarinlearn.app.data.WordEntity
import com.mandarinlearn.app.wotd.WotdSelector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class WotdSelectorTest {

    private val sampleWords = listOf(
        WordEntity("ni-hao", "你好", "nǐ hǎo", "3,3", "hello", "ni-hao.m4a", isLearned = true, sortOrder = 0),
        WordEntity("xie-xie", "谢谢", "xiè xie", "4,5", "thank you", "xie-xie.m4a", isLearned = false, sortOrder = 1),
        WordEntity("zai-jian", "再见", "zài jiàn", "4,4", "goodbye", "zai-jian.m4a", isLearned = false, sortOrder = 2)
    )

    @Test
    fun `returns null when word list is empty`() {
        val result = WotdSelector.selectForDate(emptyList(), LocalDate.of(2026, 11, 14))
        assertNull(result)
    }

    @Test
    fun `selects deterministically for same date and prioritizes unlearned words`() {
        val date = LocalDate.of(2026, 11, 14)
        val first = WotdSelector.selectForDate(sampleWords, date)
        val second = WotdSelector.selectForDate(sampleWords, date)

        assertNotNull(first)
        assertEquals(first?.id, second?.id)
        assertEquals(false, first?.isLearned)
    }

    @Test
    fun `falls back to learned words when all words are learned`() {
        val allLearned = sampleWords.map { it.copy(isLearned = true) }
        val result = WotdSelector.selectForDate(allLearned, LocalDate.of(2026, 11, 14))
        assertNotNull(result)
    }
}
