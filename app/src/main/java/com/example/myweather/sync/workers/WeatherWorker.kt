package com.example.myweather.sync.workers

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import com.example.myweather.R
import com.example.myweather.data.model.utils.toScreenState
import com.example.myweather.data.repository.SearRepository
import com.example.myweather.data.repository.WeaRepository
import com.example.myweather.widget.model.WidgetModelRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

const val TAG_Worker = "WeatherWorker"

class WeatherWorker(
    appContext: Context,
    params: WorkerParameters,
    private val searchRepository: SearRepository,
    private val weatherRepository: WeaRepository,
    private val widgetModelRepository: WidgetModelRepository
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        Log.d(TAG_Worker, "开始执行同步任务")
        //TODO：新增一个api请求天气预警信息，请求成功则给用户发送天气预警通知
//        makeStatusNotification(//TODO：测试用，正式使用时不用makeNotification
//            "111222333worker",
//            applicationContext
//        )
        return withContext(Dispatchers.IO) {
            return@withContext try {
                val favorites = searchRepository.getFavoritesSnapshot()
                favorites.forEach { favorite ->
                    try {
                        weatherRepository.getNetworkWeatherResource(
                            lng = favorite.lon,
                            lat = favorite.lat,
                            favoriteId = favorite.id
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.d(TAG_Worker, e.message.toString())
                        throw e
                    }
                }

                val weatherCaches = weatherRepository.getCachedWeatherSnapshot()
                weatherCaches.forEach {
                    val screenState = it.weather.toScreenState()
                    widgetModelRepository.updateWidgetModelDataForFavoriteCity(
                        favoriteId = it.favoriteId,
                        conditionLabel = screenState.conditionLabel,
                        currentTemperature = screenState.currentTemperature,
                        conditionIconRes = screenState.conditionIconRes
                    )
                }
                Result.success()
            } catch (e: Throwable) {
                Result.failure()
            }
        }
    }

    companion object {
        val request = PeriodicWorkRequestBuilder<WeatherWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
    }
}

//发送通知
@SuppressLint("MissingPermission")
fun makeStatusNotification(message: String, context: Context) {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = "Verbose WorkManager Notifications"
        val description = "Shows notifications whenever work starts"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel("VERBOSE_NOTIFICATION", name, importance)
        channel.description = description

        // Add the channel
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?

        notificationManager?.createNotificationChannel(channel)
    }

    // Create the notification
    val builder = NotificationCompat.Builder(context, "VERBOSE_NOTIFICATION")
        .setSmallIcon(R.drawable.ic_sunny_9)
        .setContentTitle("WorkRequest Starting")
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setVibrate(LongArray(0))

    // Show the notification
    NotificationManagerCompat.from(context).notify(1, builder.build())
}
