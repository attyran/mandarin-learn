package com.mandarinlearn.app

import com.mandarinlearn.app.data.WordJsonEntry
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WordsContentValidationTest {

    private val json = Json { ignoreUnknownKeys = false }

    // Simplified-only forms that must never appear in Traditional Chinese content (AC-1.3)
    private val simplifiedOnlyChars = setOf(
        '谢', '见', '爱', '兴', '没', '关', '系', '对', '么', '这',
        '个', '们', '来', '时', '会', '说', '国', '语', '学', '习',
        '欢', '迎', '买', '卖', '钱', '车', '东', '西', '饭', '饮',
        '卤', '面', '鸡', '笼', '盐', '咸', '饼', '凤', '汤', '鸭',
        '猪', '肠', '线', '烧', '条', '浆', '萝', '馒'
    )

    @Test
    fun `words json is valid and follows Traditional Chinese schema`() {
        val contentDir = sequenceOf(
            File("../../content"),
            File("../content"),
            File("content")
        ).firstOrNull { File(it, "words.json").exists() }
            ?: error("Could not locate content/words.json")

        val wordsFile = File(contentDir, "words.json")
        val entries = json.decodeFromString<List<WordJsonEntry>>(wordsFile.readText())

        assertTrue("Expected at least 10 starter words", entries.size >= 10)

        val seenIds = mutableSetOf<String>()
        for (entry in entries) {
            assertTrue("Duplicate word id: ${entry.id}", seenIds.add(entry.id))
            assertTrue(
                "ID must be kebab-case ASCII: ${entry.id}",
                entry.id.matches(Regex("^[a-z0-9-]+$"))
            )
            assertFalse("Hanzi must not be blank for ${entry.id}", entry.hanzi.isBlank())
            assertTrue(
                "Hanzi for ${entry.id} (${entry.hanzi}) must use Traditional Chinese, not Simplified (AC-1.3)",
                entry.hanzi.none { it in simplifiedOnlyChars }
            )
            assertFalse("English must not be blank for ${entry.id}", entry.english.isBlank())

            val syllables = entry.pinyin.trim().split(Regex("\\s+"))
            assertEquals(
                "Syllable count must match tones count for ${entry.id}",
                syllables.size,
                entry.tones.size
            )
            assertTrue(
                "Tones must be between 1 and 5 for ${entry.id}",
                entry.tones.all { it in 1..5 }
            )
            assertEquals(
                "Audio filename should match <id>.m4a for ${entry.id}",
                "${entry.id}.m4a",
                entry.audio
            )
        }
    }
}
