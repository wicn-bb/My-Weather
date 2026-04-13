package com.example.myweather

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.work.Configuration
import com.example.myweather.data.WeatherContainer
import com.example.myweather.data.model.WeatherPreferencesSerializer
import com.example.myweather.datastore.WeatherPreferences
import com.example.myweather.sync.initializers.Sync

val Context.weatherPreferencesDataStore: DataStore<WeatherPreferences> by dataStore(
    fileName = "weather_prefs.pb",
    serializer = WeatherPreferencesSerializer
)

@RequiresApi(Build.VERSION_CODES.O)
class WeatherApplication: Application(), Configuration.Provider {
    val container: WeatherContainer by lazy(LazyThreadSafetyMode.NONE) {
        WeatherContainer(this)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(container.weatherWorkerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        Sync.initialize(context = this)//启动workManager
    }

    companion object{
        const val PRIVATE_KEY = ""
        const val KEY_ID = ""
        const val PROJECT_ID = ""
    }
}