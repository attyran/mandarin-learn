package com.mandarinlearn.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.IOException

@Composable
internal fun rememberHasRecording(audioFile: String): Boolean {
    val assets = LocalContext.current.assets
    return remember(assets, audioFile) {
        try {
            assets.list("audio")?.contains(audioFile) == true
        } catch (_: IOException) {
            false
        }
    }
}
