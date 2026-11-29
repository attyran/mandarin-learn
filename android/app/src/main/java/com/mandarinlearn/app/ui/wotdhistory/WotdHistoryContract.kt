package com.mandarinlearn.app.ui.wotdhistory

import com.mandarinlearn.app.data.WotdHistoryEntry

object WotdHistoryContract {
    sealed interface UiState {
        data object Loading : UiState
        data class Success(val entries: List<WotdHistoryEntry>) : UiState
        data object Error : UiState
    }

    sealed interface Intent {
        data object LoadHistory : Intent
    }
}
