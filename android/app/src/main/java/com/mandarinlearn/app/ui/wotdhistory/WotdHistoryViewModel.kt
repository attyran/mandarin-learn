package com.mandarinlearn.app.ui.wotdhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mandarinlearn.app.data.WordRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class WotdHistoryViewModel(private val repository: WordRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<WotdHistoryContract.UiState>(WotdHistoryContract.UiState.Loading)
    val uiState: StateFlow<WotdHistoryContract.UiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        onIntent(WotdHistoryContract.Intent.LoadHistory)
    }

    fun onIntent(intent: WotdHistoryContract.Intent) {
        when (intent) {
            WotdHistoryContract.Intent.LoadHistory -> loadHistory()
        }
    }

    private fun loadHistory() {
        if (loadJob?.isActive == true) return
        _uiState.value = WotdHistoryContract.UiState.Loading
        loadJob = viewModelScope.launch {
            repository.observeWotdHistory()
                .catch { _uiState.value = WotdHistoryContract.UiState.Error }
                .collect { entries -> _uiState.value = WotdHistoryContract.UiState.Success(entries) }
        }
    }

    class Factory(private val repository: WordRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WotdHistoryViewModel(repository) as T
        }
    }
}
