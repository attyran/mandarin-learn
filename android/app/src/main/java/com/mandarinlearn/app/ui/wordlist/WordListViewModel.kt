package com.mandarinlearn.app.ui.wordlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mandarinlearn.app.data.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class WordListViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WordListContract.UiState>(WordListContract.UiState.Loading)
    val uiState: StateFlow<WordListContract.UiState> = _uiState.asStateFlow()

    init {
        onIntent(WordListContract.Intent.LoadWords)
    }

    fun onIntent(intent: WordListContract.Intent) {
        when (intent) {
            is WordListContract.Intent.LoadWords -> loadWords()
        }
    }

    private fun loadWords() {
        viewModelScope.launch {
            try {
                repository.seedIfNeeded()
                repository.allWords
                    .catch { e ->
                        _uiState.value = WordListContract.UiState.Error(
                            e.message ?: "Failed to load words"
                        )
                    }
                    .collect { words ->
                        _uiState.value = WordListContract.UiState.Success(
                            words = words,
                            learnedCount = words.count { it.isLearned }
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = WordListContract.UiState.Error(
                    e.message ?: "Failed to initialize vocabulary"
                )
            }
        }
    }

    class Factory(private val repository: WordRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WordListViewModel(repository) as T
        }
    }
}
