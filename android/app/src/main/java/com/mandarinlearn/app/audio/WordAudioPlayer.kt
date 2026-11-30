package com.mandarinlearn.app.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams

class WordAudioPlayer(
    private val context: Context
) {
    private var mediaPlayer: MediaPlayer? = null

    companion object {
        const val NORMAL_SPEED = 1.0f
        const val SLOW_SPEED = 0.65f
    }

    /**
     * Plays an audio clip from assets/audio/<audioFile> at the given speed.
     * Re-tapping while playing stops and restarts from the beginning (AC-3.3, AC-3.4).
     * Calls [onError] instead of crashing if the asset is missing or invalid (AC-3.5).
     */
    fun play(
        audioFile: String,
        speed: Float = NORMAL_SPEED,
        onError: (String) -> Unit = {}
    ) {
        release()
        try {
            val afd = context.assets.openFd("audio/$audioFile")
            val player = MediaPlayer()
            mediaPlayer = player
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            player.setOnCompletionListener { mp ->
                mp.release()
                if (mediaPlayer === mp) {
                    mediaPlayer = null
                }
            }
            player.setOnErrorListener { mp, _, _ ->
                mp.release()
                if (mediaPlayer === mp) {
                    mediaPlayer = null
                }
                onError(audioFile)
                true
            }
            player.prepare()
            player.playbackParams = PlaybackParams().setSpeed(speed)
            player.start()
        } catch (_: Exception) {
            release()
            onError(audioFile)
        }
    }

    fun release() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
