package com.mandarinlearn.app.ui.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.mandarinlearn.app.R
import com.mandarinlearn.app.audio.WordAudioPlayer
import kotlinx.coroutines.launch

@Composable
internal fun rememberWordRecordingPlayback(snackbarHostState: SnackbarHostState): (String) -> Unit {
    val context = LocalContext.current
    val resources by rememberUpdatedState(LocalResources.current)
    val player = remember(context) { WordAudioPlayer(context) }
    val scope = rememberCoroutineScope()

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    return remember(player, snackbarHostState, scope) {
        { audioFile ->
            player.play(audioFile) { failedFile ->
                scope.launch {
                    snackbarHostState.showSnackbar(
                        resources.getString(R.string.audio_error_message, failedFile)
                    )
                }
            }
        }
    }
}
