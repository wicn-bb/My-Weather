package com.example.myweather.data.repository

import android.util.Log
import androidx.datastore.core.DataStore
import com.example.myweather.datastore.WeatherPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException

private const val TAG_WEATHER_PREFERENCES = "WeatherPreferencesRepo"

interface PreferRepository {
    fun observeCompletedFlow(): Flow<Boolean>
    suspend fun completeOnboarding()
}

class PreferencesRepository(
    private val weatherPreferencesDataStore: DataStore<WeatherPreferences>
) : PreferRepository {
    //判断hasCompletedOnboarding-是否首次打开app-是否需要手动选择城市
    override fun observeCompletedFlow(): Flow<Boolean> = weatherPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.d(TAG_WEATHER_PREFERENCES, "Error on reading DataStore.", exception)
                emit(WeatherPreferences.getDefaultInstance())
            } else {
                throw IllegalStateException(exception.message)
            }
        }
        .map { it.hasCompletedOnboarding }

    override suspend fun completeOnboarding() {
        weatherPreferencesDataStore.updateData { current ->
            current.toBuilder()
                .setHasCompletedOnboarding(true)
                .build()
        }
    }
}
