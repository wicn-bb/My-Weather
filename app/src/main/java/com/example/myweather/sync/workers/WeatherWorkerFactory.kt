package com.example.myweather.sync.workers

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.myweather.data.repository.SearRepository
import com.example.myweather.data.repository.WeaRepository
import com.example.myweather.widget.model.WidgetModelRepository

class WeatherWorkerFactory(
    private val searchRepository: SearRepository,
    private val weatherRepository: WeaRepository,
    private val widgetModelRepository: WidgetModelRepository
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        params: WorkerParameters
    ): ListenableWorker? {
        return when (workerClassName) {
            WeatherWorker::class.java.name -> WeatherWorker(
                appContext = appContext,
                params = params,
                searchRepository = searchRepository,
                weatherRepository = weatherRepository,
                widgetModelRepository = widgetModelRepository
            )
            else -> null
        }
    }
}