package com.mandarinlearn.app.ui.wotdhistory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mandarinlearn.app.R
import com.mandarinlearn.app.ui.components.WordListRow
import com.mandarinlearn.app.ui.components.rememberWordRecordingPlayback
import com.mandarinlearn.app.ui.theme.PaperCreamBackground
import com.mandarinlearn.app.ui.theme.SecondaryInk
import com.mandarinlearn.app.ui.theme.VermilionSeal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun WotdHistoryScreen(
    viewModel: WotdHistoryViewModel,
    onWordClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val playRecording = rememberWordRecordingPlayback(snackbarHostState)
    val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(LocalConfiguration.current.locales[0])

    Scaffold(
        containerColor = PaperCreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp)
        ) {
            TextButton(onClick = onBack) {
                Text(text = stringResource(R.string.back_to_words), color = SecondaryInk)
            }
            Text(
                text = stringResource(R.string.wotd_history_title),
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                style = MaterialTheme.typography.titleLarge
            )

            when (val currentState = state) {
                WotdHistoryContract.UiState.Loading -> HistoryMessage {
                    CircularProgressIndicator()
                }
                WotdHistoryContract.UiState.Error -> HistoryMessage {
                    Text(
                        text = stringResource(R.string.wotd_history_error),
                        textAlign = TextAlign.Center,
                        color = VermilionSeal
                    )
                }
                is WotdHistoryContract.UiState.Success -> {
                    if (currentState.entries.isEmpty()) {
                        HistoryMessage {
                            Text(
                                text = stringResource(R.string.wotd_history_empty),
                                textAlign = TextAlign.Center,
                                color = SecondaryInk
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(currentState.entries, key = { it.epochDay }) { entry ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = LocalDate.ofEpochDay(entry.epochDay).format(dateFormatter),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SecondaryInk
                                    )
                                    WordListRow(
                                        word = entry.word,
                                        onPlayRecording = playRecording,
                                        onClick = { onWordClick(entry.word.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryMessage(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
        content()
    }
}
