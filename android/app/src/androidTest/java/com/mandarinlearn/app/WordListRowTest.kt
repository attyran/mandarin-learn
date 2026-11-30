package com.mandarinlearn.app

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mandarinlearn.app.data.WordEntity
import com.mandarinlearn.app.ui.components.WordListRow
import com.mandarinlearn.app.ui.theme.MandarinLearnTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WordListRowTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun speakerTapPlaysItsRecordingAndRowTapOpensTheWord() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val recorded = WordEntity("ni-hao", "你好", "nǐ hǎo", "3,3", "hello", "ni-hao.m4a")
        val unrecorded = WordEntity("peng-you", "朋友", "péng yǒu", "2,3", "friend", "missing-test-clip.m4a")
        val played = mutableListOf<String>()
        val opened = mutableListOf<String>()

        compose.setContent {
            MandarinLearnTheme {
                Column {
                    WordListRow(
                        word = recorded,
                        onPlayRecording = { played.add(it) },
                        onClick = { opened.add(recorded.id) }
                    )
                    WordListRow(
                        word = unrecorded,
                        onPlayRecording = { played.add(it) },
                        onClick = { opened.add(unrecorded.id) }
                    )
                }
            }
        }

        compose.onNodeWithContentDescription(context.getString(R.string.play_word_recording, recorded.hanzi))
            .assertHasClickAction()
            .performTouchInput { click() }
        compose.runOnIdle {
            assertEquals(listOf(recorded.audioFile), played)
            assertEquals(emptyList<String>(), opened)
        }

        compose.onNodeWithText(recorded.hanzi, useUnmergedTree = true)
            .performTouchInput { click() }
        compose.runOnIdle {
            assertEquals(listOf(recorded.audioFile), played)
            assertEquals(listOf(recorded.id), opened)
        }

        compose.onNodeWithContentDescription(context.getString(R.string.play_word_recording, unrecorded.hanzi))
            .assertDoesNotExist()
    }
}
