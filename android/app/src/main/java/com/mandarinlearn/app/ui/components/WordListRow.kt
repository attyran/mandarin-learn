package com.mandarinlearn.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mandarinlearn.app.R
import com.mandarinlearn.app.data.WordEntity
import com.mandarinlearn.app.ui.theme.PaperBorder
import com.mandarinlearn.app.ui.theme.PaperCardSurface
import com.mandarinlearn.app.ui.theme.PaperCreamBackground
import com.mandarinlearn.app.ui.theme.SecondaryInk
import com.mandarinlearn.app.ui.theme.VermilionSeal

@Composable
fun WordListRow(
    word: WordEntity,
    onPlayRecording: (String) -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = PaperCardSurface,
        border = BorderStroke(1.dp, PaperBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = word.hanzi,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                TonePinyinText(
                    pinyin = word.pinyin,
                    tones = word.tones,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = word.english,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.padding(start = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (rememberHasRecording(word.audioFile)) {
                    IconButton(onClick = { onPlayRecording(word.audioFile) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_recording_available),
                            contentDescription = stringResource(R.string.play_word_recording, word.hanzi),
                            modifier = Modifier.size(20.dp),
                            tint = SecondaryInk
                        )
                    }
                }
                LearnedStatusSeal(isLearned = word.isLearned)
            }
        }
    }
}

@Composable
private fun LearnedStatusSeal(isLearned: Boolean) {
    if (isLearned) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = VermilionSeal.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, VermilionSeal)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.learned_badge),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = VermilionSeal,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = PaperCreamBackground,
            border = BorderStroke(1.dp, PaperBorder)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryInk)
                )
            }
        }
    }
}
