package com.example.myweather.data.repository

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.myweather.data.dao.WeatherCacheDao
import com.example.myweather.data.model.Weather
import com.example.myweather.data.model.utils.toWeather
import com.example.myweather.data.model.utils.toWeatherCache
import com.example.myweather.data.network.WeatherApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import okio.IOException
import kotlin.collections.map

const val TAG = "WeatherApiService"

interface WeaRepository {
    fun getCachedWeatherSnapshot(): List<CachedWeatherEntry>
    fun getCachedWeather(): Flow<List<CachedWeatherEntry>>
    fun getCachedWeatherByFavoriteId(favoriteId: Int): Flow<CachedWeatherEntry?>
    suspend fun getNetworkWeatherResource(lng: String, lat: String, favoriteId: Int)
    suspend fun isExitedAndCacheNotExpired(favoriteId: Int): Boolean
}

class WeatherRepository(
    private val weatherApiService: WeatherApiService,//网络weather来源
    private val weatherCacheDao: WeatherCacheDao,//本地缓存weather数据库--单一可靠数据源
    private val json: Json
) : WeaRepository {
    //挂起函数的返回值应该为void，请求成功直接修改数据流，请求失败应抛出异常
    //TODO:searchViewModel同步delete天气数据

    override fun getCachedWeatherSnapshot(): List<CachedWeatherEntry> = weatherCacheDao.getAll()
        .map { cache ->
            CachedWeatherEntry(
                favoriteId = cache.favoriteId,
                weather = cache.toWeather(json),
                cachedAtEpochMillis = cache.cachedAtEpochMillis//缓存时间
            )
        }

    //observe本地缓存数据流
    override fun getCachedWeather(): Flow<List<CachedWeatherEntry>> = weatherCacheDao.observeAll()
        .map { caches ->
            caches.map { cache ->
                CachedWeatherEntry(
                    favoriteId = cache.favoriteId,
                    weather = cache.toWeather(json),
                    cachedAtEpochMillis = cache.cachedAtEpochMillis//缓存时间
                )
            }
        }
    //observe给定城市的天气数据流
    override fun getCachedWeatherByFavoriteId(favoriteId: Int): Flow<CachedWeatherEntry?> =
        weatherCacheDao.observeByFavoriteId(favoriteId)
            .map{ cache ->
                if (cache != null) {
                    CachedWeatherEntry(
                        favoriteId = cache.favoriteId,
                        weather = cache.toWeather(json),
                        cachedAtEpochMillis = cache.cachedAtEpochMillis//缓存时间
                    )
                } else {
                    null
                }
            }
    //请求网络数据流-请求出错会throw exception-不出错就正常写回数据库
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getNetworkWeatherResource(lng: String, lat: String, favoriteId: Int) = coroutineScope {
        //单个参数请求？list多个参数请求？
        try {
            val location = "$lng,$lat"
            val realtimeDeferred = async { weatherApiService.getRealtimeWeather(location) }
            val dailyDeferred = async { weatherApiService.getDailyWeather(location) }
            val hourlyDeferred = async { weatherApiService.getHourlyWeather(location) }

            val realtimeWeather = realtimeDeferred.await()
            val dailyWeather = dailyDeferred.await()
            val hourlyWeather = hourlyDeferred.await()

            if (
                realtimeWeather.code == "200" &&
                dailyWeather.code == "200" &&
                hourlyWeather.code == "200"
            ) {
                val weather = Weather(
                    realtime = realtimeWeather.now,
                    daily = dailyWeather.daily,
                    hourly = hourlyWeather.hourly
                )
                weatherCacheDao.upsert(weather.toWeatherCache(favoriteId = favoriteId,json = json))
            } else {
                Log.d(TAG,"realtime code=${realtimeWeather.code}, daily code=${dailyWeather.code}, " +
                        "hourly code=${hourlyWeather.code}")
                throw IllegalStateException(
                    "当前天气获取失败"
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            throw IllegalStateException("网络异常，请稍后重试")
        } catch (e: Exception) {
            throw IllegalStateException(e.message)
        }
    }

    //判断数据是否失效//TODO:
    override suspend fun isExitedAndCacheNotExpired(favoriteId: Int): Boolean {
        val cache = weatherCacheDao.getByFavoriteId(favoriteId) ?: return false
        return System.currentTimeMillis() - cache.cachedAtEpochMillis < CACHE_EXPIRE_MILLIS
    }

    companion object {
        const val CACHE_EXPIRE_MILLIS: Long = 15 * 60 * 1000L//15分钟
    }
}

data class CachedWeatherEntry(
    val favoriteId: Int,
    val weather: Weather,
    val cachedAtEpochMillis: Long
)