package com.mandarinlearn.app.wotd

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object WotdScheduler {
    private const val WORK_NAME = "daily_word_of_the_day_work"
    private const val TARGET_HOUR = 9

    /**
     * Schedules a daily periodic WorkManager job targeting ~9:00 AM local time (AC-4.1).
     */
    fun scheduleDaily(context: Context) {
        WotdWorker.ensureChannel(context)

        val now = LocalDateTime.now()
        var nextRun = now.withHour(TARGET_HOUR).withMinute(0).withSecond(0).withNano(0)
        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1)
        }
        val initialDelayMinutes = Duration.between(now, nextRun).toMinutes().coerceAtLeast(1L)

        val workRequest = PeriodicWorkRequestBuilder<WotdWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
