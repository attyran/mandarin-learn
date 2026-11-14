package com.mandarinlearn.app.wotd

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mandarinlearn.app.MainActivity
import com.mandarinlearn.app.R
import com.mandarinlearn.app.data.AppDatabase
import com.mandarinlearn.app.data.WordRepository
import java.time.LocalDate

class WotdWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val repository = WordRepository(db.wordDao(), applicationContext)
        repository.seedIfNeeded()

        val allWords = db.wordDao().getAllWords()
        val selectedWord = WotdSelector.selectForDate(allWords, LocalDate.now())
            ?: return Result.success()

        postNotification(selectedWord.id, selectedWord.hanzi, selectedWord.pinyin, selectedWord.english)
        return Result.success()
    }

    private fun postNotification(wordId: String, hanzi: String, pinyin: String, english: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(applicationContext)

        val deepLinkIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("mandarinlearn://word/$wordId"),
            applicationContext,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            wordId.hashCode(),
            deepLinkIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(applicationContext.getString(R.string.wotd_notification_title, hanzi))
            .setContentText(applicationContext.getString(R.string.wotd_notification_body, pinyin, english))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "wotd_channel"
        const val NOTIFICATION_ID = 1001

        fun ensureChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.wotd_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.wotd_channel_description)
            }
            manager.createNotificationChannel(channel)
        }
    }
}
