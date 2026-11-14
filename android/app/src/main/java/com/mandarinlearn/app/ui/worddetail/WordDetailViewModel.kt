package com.mandarinlearn.app.ui.worddetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mandarinlearn.app.data.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class WordDetailViewModel(
    private val wordId: String,
    private val repository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WordDetailContract.UiState>(WordDetailContract.UiState.Loading)
    val uiState: StateFlow<WordDetailContract.UiState> = _uiState.asStateFlow()

    init {
        observeWord()
    }

    fun onIntent(intent: WordDetailContract.Intent) {
        when (intent) {
            is WordDetailContract.Intent.ToggleLearned -> toggleLearned()
            is WordDetailContract.Intent.AudioPlaybackFailed -> setAudioError(intent.audioFile)
            is WordDetailContract.Intent.DismissAudioError -> setAudioError(null)
        }
    }

    private fun observeWord() {
        viewModelScope.launch {
            repository.seedIfNeeded()
            repository.observeWord(wordId)
                .catch { e ->
                    _uiState.value = WordDetailContract.UiState.Error(
                        e.message ?: "Failed to load word"
                    )
                }
                .collect { entity ->
                    if (entity == null) {
                        _uiState.value = WordDetailContract.UiState.Error("Word not found: $wordId")
                    } else {
                        val currentAudioError = (_uiState.value as? WordDetailContract.UiState.Success)?.audioError
                        _uiState.value = WordDetailContract.UiState.Success(
                            word = entity,
                            audioError = currentAudioError
                        )
                    }
                }
        }
    }

    private fun toggleLearned() {
        val current = (_uiState.value as? WordDetailContract.UiState.Success)?.word ?: return
        viewModelScope.launch {
            repository.setWordLearned(wordId = current.id, isLearned = !current.isLearned)
        }
    }

    private fun setAudioError(audioFile: String?) {
        val current = _uiState.value as? WordDetailContract.UiState.Success ?: return
        _uiState.value = current.copy(audioError = audioFile)
    }

    class Factory(
        private val wordId: String,
        private val repository: WordRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WordDetailViewModel(wordId, repository) as T
        }
    }
}
