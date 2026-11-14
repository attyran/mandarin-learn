package com.mandarinlearn.app

import android.app.Application
import com.mandarinlearn.app.data.AppDatabase
import com.mandarinlearn.app.data.WordRepository
import com.mandarinlearn.app.wotd.WotdScheduler

class MandarinLearnApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: WordRepository by lazy { WordRepository(database.wordDao(), this) }

    override fun onCreate() {
        super.onCreate()
        WotdScheduler.scheduleDaily(this)
    }
}
