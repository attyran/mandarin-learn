# Android Architecture Specification

## 1. Presentation Pattern: MVI with Feature Contracts

Every feature screen in the Android app (`com.mandarinlearn.app`) MUST use **Model-View-Intent (MVI)** structured around a single `<Feature>Contract` object that groups `UiState` and `Intent`.

### Canonical Contract Template

```kotlin
object FeatureContract {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(...) : UiState
        data class Error(val message: String) : UiState
    }

    sealed interface Intent {
        data class SomeAction(...) : Intent
    }
}
```

### Rules
1. **Single Contract per Feature:** Each feature package (`ui/wordlist`, `ui/worddetail`, etc.) defines a `<Feature>Contract` object containing `sealed interface UiState` and `sealed interface Intent`.
2. **Unidirectional Data Flow:**
   - The `ViewModel` exposes a single `val uiState: StateFlow<FeatureContract.UiState>`.
   - The Composable UI observes `uiState` and dispatches user actions exclusively through `fun onIntent(intent: FeatureContract.Intent)`.
3. **Immutable State:** All `UiState` implementations must be `data object` or immutable `data class` types.

---

## 2. MVP Feature Contracts

### 2.1 Word List (`WordListContract`)

```kotlin
package com.mandarinlearn.app.ui.wordlist

import com.mandarinlearn.app.data.WordEntity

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
```

### 2.2 Word Detail (`WordDetailContract`)

```kotlin
package com.mandarinlearn.app.ui.worddetail

import com.mandarinlearn.app.data.WordEntity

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
```

### 2.3 Word of the Day History (`WotdHistoryContract`)

`UiState` includes `Loading`, `Success` with dated vocabulary entries, and `Error`. A `LoadHistory` intent starts observing saved picks. The screen updates when today's pick is saved.
