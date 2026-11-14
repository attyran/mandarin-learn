package com.mandarinlearn.app.ui.wordlist

import com.mandarinlearn.app.data.WordEntity

/**
 * Defines the contract for the Word List feature, grouping UI state and user intents.
 */
object WordListContract {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val words: List<WordEntity>,
            val learnedCount: Int
        ) : UiState
        data class Error(val message: String) : UiState
    }

    sealed interface Intent {
        data object LoadWords : Intent
    }
}
