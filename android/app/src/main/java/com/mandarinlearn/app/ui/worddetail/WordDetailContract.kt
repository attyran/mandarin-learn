package com.mandarinlearn.app.ui.worddetail

import com.mandarinlearn.app.data.WordEntity

/**
 * Defines the contract for the Word Detail feature, grouping UI state and user intents.
 */
object WordDetailContract {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val word: WordEntity,
            val audioError: String? = null
        ) : UiState
        data class Error(val message: String) : UiState
    }

    sealed interface Intent {
        data object ToggleLearned : Intent
        data class AudioPlaybackFailed(val audioFile: String) : Intent
        data object DismissAudioError : Intent
    }
}
