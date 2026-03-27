package com.example.myweather.data.model.utils

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.myweather.data.entity.Favorite
import com.example.myweather.data.entity.WeatherCache
import com.example.myweather.data.model.DailyResponse
import com.example.myweather.data.model.HourlyResponse
import com.example.myweather.data.model.LocationDetail
import com.example.myweather.data.model.Weather
import com.example.myweather.data.model.getSky
import com.example.myweather.ui.detail.DetailScreenState
import com.example.myweather.ui.home.DailyForecastScreenState
import com.example.myweather.ui.home.HourlyForecastScreenState
import com.example.myweather.ui.home.WeatherScreenState
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@RequiresApi(Build.VERSION_CODES.O)
private val hourFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@RequiresApi(Build.VERSION_CODES.O)
private val dayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd")

//TODO:json?
fun Weather.toWeatherCache(
    favoriteId: Int,
    json: Json,
    cachedAtEpochMillis: Long = System.currentTimeMillis()
): WeatherCache {
    return WeatherCache(
        favoriteId = favoriteId,
        weatherJson = json.encodeToString(this),
        cachedAtEpochMillis = cachedAtEpochMillis
    )
}

fun WeatherCache.toWeather(json: Json): Weather {
    return json.decodeFromString(weatherJson)
}

fun LocationDetail.toFavorite(): Favorite {
    return Favorite(
        lon = lon,
        lat = lat,
        name = name,
        adm2 = adm2,
        adm1 = adm1,
        country = country
    )
}

@RequiresApi(Build.VERSION_CODES.O)
fun Weather.toScreenState(): WeatherScreenState {
    val currentTemperature = realtime.temp
    val todayTempMax = daily.firstOrNull()?.tempMax ?: currentTemperature
    val todayTempMin = daily.firstOrNull()?.tempMin ?: currentTemperature
    return WeatherScreenState(
        currentTemperature = realtime.temp,
        conditionLabel = realtime.text,
        highTemperature = todayTempMax,
        lowTemperature = todayTempMin,
        feelsLikeTemperature = realtime.feelsLike,
        backgroundRes = getSky(realtime.icon).bg,
        conditionIconRes = getSky(realtime.icon).icon,
        hourlyForecast = buildHourlyForecast(hourly),
        dailyForecast = buildDailyForecast(daily)
    )
}

@RequiresApi(Build.VERSION_CODES.O)
private fun buildHourlyForecast(hourly: List<HourlyResponse.Hourly>): List<HourlyForecastScreenState> {
    return hourly.map { hour ->
        HourlyForecastScreenState(
            timeLabel = OffsetDateTime.parse(hour.fxTime).format(hourFormatter),
            conditionLabel = hour.text,
            temperature = hour.temp,
            precipitationChance = hour.pop,
            iconRes = getSky(hour.icon).icon
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun buildDailyForecast(daily: List<DailyResponse.Daily>): List<DailyForecastScreenState> {
    return daily.map { day ->
        DailyForecastScreenState(
            dayLabel = LocalDate.parse(day.fxDate).format(dayFormatter),
            sunrise = formatTime(day.sunrise),
            sunset = formatTime(day.sunset),
            highTemperature = day.tempMax,
            lowTemperature = day.tempMin,
            iconDayRes = getSky(day.iconDay).icon,
            iconNightRes = getSky(day.iconNight).icon,
            conditionDayLabel = day.textDay,
            conditionNightLabel = day.textNight,
            humidity = day.humidity
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun DailyResponse.Daily.toDetailScreenState(locationLabel: String): DetailScreenState {
    val conditionLabel = if (textDay == textNight) textDay else "${textDay}转${textNight}"
    return DetailScreenState(
        dayLabel = LocalDate.parse(fxDate).format(dayFormatter),
        locationLabel = locationLabel,
        sunrise = formatTime(sunrise),
        sunset = formatTime(sunset),
        highTemperature = tempMax,
        lowTemperature = tempMin,
        iconDayRes = getSky(iconDay).icon,
        iconNightRes = getSky(iconNight).icon,
        backgroundRes = getSky(iconDay).bg,
        conditionLabel = conditionLabel,
        humidity = humidity,
        uvIndex = uvIndex,
        windDirDay = windDirDay,
        windScaleDay = windScaleDay
    )
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatTime(value: String?): String {
    if (value.isNullOrBlank() || value == "--") {
        return "--"
    }

    return runCatching {
        LocalTime.parse(value).format(hourFormatter)
    }.getOrDefault(value)
}
