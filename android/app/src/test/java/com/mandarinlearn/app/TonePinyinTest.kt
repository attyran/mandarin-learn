package com.mandarinlearn.app

import com.mandarinlearn.app.ui.components.SyllableTone
import com.mandarinlearn.app.ui.components.pairSyllablesWithTones
import org.junit.Assert.assertEquals
import org.junit.Test

class TonePinyinTest {

    @Test
    fun `pairs each pinyin syllable with its corresponding tone`() {
        val pairs = pairSyllablesWithTones("wǒ ài nǐ", listOf(3, 4, 3))
        assertEquals(
            listOf(
                SyllableTone("wǒ", 3),
                SyllableTone("ài", 4),
                SyllableTone("nǐ", 3)
            ),
            pairs
        )
    }

    @Test
    fun `defaults missing tone entries to neutral tone 5`() {
        val pairs = pairSyllablesWithTones("xiè xie", listOf(4))
        assertEquals(
            listOf(
                SyllableTone("xiè", 4),
                SyllableTone("xie", 5)
            ),
            pairs
        )
    }
}
