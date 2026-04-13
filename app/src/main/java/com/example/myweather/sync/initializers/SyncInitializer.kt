package com.example.myweather.sync.initializers

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import com.example.myweather.sync.workers.WeatherWorker

object Sync {
    fun initialize(context: Context) {
        WorkManager.getInstance(context).apply {
            enqueueUniquePeriodicWork(
                SYNC_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                WeatherWorker.request
            )
        }
    }
}

internal const val SYNC_WORK_NAME = "SyncWorkName"