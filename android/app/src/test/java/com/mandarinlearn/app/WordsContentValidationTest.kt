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

    @Test
    fun `words json is valid and all audio files exist`() {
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

            val audioFile = File(contentDir, "audio/${entry.audio}")
            assertTrue(
                "Missing or empty audio file for ${entry.id}: ${audioFile.path}",
                audioFile.exists() && audioFile.length() > 1000
            )
        }
    }
}
