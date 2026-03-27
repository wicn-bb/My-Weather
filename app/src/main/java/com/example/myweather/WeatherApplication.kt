package com.example.myweather

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.example.myweather.data.WeatherContainer
import com.example.myweather.data.model.WeatherPreferencesSerializer
import com.example.myweather.datastore.WeatherPreferences

val Context.weatherPreferencesDataStore: DataStore<WeatherPreferences> by dataStore(
    fileName = "weather_prefs.pb",
    serializer = WeatherPreferencesSerializer
)

@RequiresApi(Build.VERSION_CODES.O)
class WeatherApplication: Application() {
    lateinit var container: WeatherContainer

    override fun onCreate() {
        super.onCreate()
        container = WeatherContainer(this)
    }

    companion object{
        const val PRIVATE_KEY = ""//TODO:add key
        const val KEY_ID = ""
        const val PROJECT_ID = ""
    }
}