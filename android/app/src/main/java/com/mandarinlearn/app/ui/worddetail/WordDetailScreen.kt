package com.mandarinlearn.app.ui.worddetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mandarinlearn.app.R
import com.mandarinlearn.app.audio.WordAudioPlayer
import com.mandarinlearn.app.ui.components.TonePinyinText
import com.mandarinlearn.app.ui.components.rememberHasRecording
import com.mandarinlearn.app.ui.theme.PaperBorder
import com.mandarinlearn.app.ui.theme.PaperCardSurface
import com.mandarinlearn.app.ui.theme.PaperCreamBackground
import com.mandarinlearn.app.ui.theme.PrimaryInk
import com.mandarinlearn.app.ui.theme.SecondaryInk
import com.mandarinlearn.app.ui.theme.VermilionSeal

@Composable
fun WordDetailScreen(
    viewModel: WordDetailViewModel,
    backLabel: String,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val audioPlayer = remember { WordAudioPlayer(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(Unit) {
        onDispose {
            audioPlayer.release()
        }
    }

    val audioErrorFile = (state as? WordDetailContract.UiState.Success)?.audioError
    val audioErrorMessage = audioErrorFile?.let {
        stringResource(R.string.audio_error_message, it)
    }
    LaunchedEffect(audioErrorFile) {
        if (audioErrorMessage != null) {
            snackbarHostState.showSnackbar(audioErrorMessage)
            viewModel.onIntent(WordDetailContract.Intent.DismissAudioError)
        }
    }

    Scaffold(
        containerColor = PaperCreamBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when (val currentState = state) {
            is WordDetailContract.UiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Loading...", style = MaterialTheme.typography.bodyLarge)
                }
            }

            is WordDetailContract.UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = VermilionSeal
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = onBack) {
                        Text(text = backLabel, color = SecondaryInk)
                    }
                }
            }

            is WordDetailContract.UiState.Success -> {
                val currentWord = currentState.word
                val voiceName = stringResource(R.string.voice_name)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        TextButton(onClick = onBack) {
                            Text(
                                text = backLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryInk
                            )
                        }
                    }

                    // Direction A: Ink and Paper Flashcard
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = PaperCardSurface,
                        border = BorderStroke(1.dp, PaperBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = currentWord.hanzi,
                                style = MaterialTheme.typography.displayLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            TonePinyinText(
                                pinyin = currentWord.pinyin,
                                tones = currentWord.tones,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = currentWord.english,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(36.dp))

                            if (rememberHasRecording(currentWord.audioFile)) {
                                // Primary "Hear [NAME] say it" button (1.0x)
                                Button(
                                    onClick = {
                                        audioPlayer.play(
                                            audioFile = currentWord.audioFile,
                                            speed = WordAudioPlayer.NORMAL_SPEED,
                                            onError = { failedFile ->
                                                viewModel.onIntent(
                                                    WordDetailContract.Intent.AudioPlaybackFailed(failedFile)
                                                )
                                            }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VermilionSeal,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.hear_voice_say_it, voiceName),
                                        style = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Slow speed button (0.65x)
                                OutlinedButton(
                                    onClick = {
                                        audioPlayer.play(
                                            audioFile = currentWord.audioFile,
                                            speed = WordAudioPlayer.SLOW_SPEED,
                                            onError = { failedFile ->
                                                viewModel.onIntent(
                                                    WordDetailContract.Intent.AudioPlaybackFailed(failedFile)
                                                )
                                            }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, PaperBorder)
                                ) {
                                    Text(
                                        text = stringResource(R.string.slow_speed_label),
                                        style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryInk)
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.recording_unavailable),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SecondaryInk
                                )
                            }
                        }
                    }

                    // Bottom "Got it" learned toggle (AC-3.6)
                    val isLearned = currentWord.isLearned
                    OutlinedButton(
                        onClick = { viewModel.onIntent(WordDetailContract.Intent.ToggleLearned) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (isLearned) VermilionSeal else PaperBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isLearned) VermilionSeal.copy(alpha = 0.12f) else PaperCardSurface
                        )
                    ) {
                        Text(
                            text = if (isLearned) "✓ ${stringResource(R.string.got_it)}" else stringResource(R.string.got_it),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = if (isLearned) VermilionSeal else PrimaryInk
                            )
                        )
                    }
                }
            }
        }
    }
}
