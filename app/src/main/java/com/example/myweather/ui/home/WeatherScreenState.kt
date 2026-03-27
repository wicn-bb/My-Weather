package com.example.myweather.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.myweather.R

data class WeatherScreenState(
    val currentTemperature: Float = 0f,//实时气温
    val conditionLabel: String = "",//实时天气text
    val highTemperature: Float = 0f,//当天最高温
    val lowTemperature: Float = 0f,//当天最低温
    val feelsLikeTemperature: Float = 0f,//当天体感温度
    val backgroundRes: Int = R.drawable.bg_sunny_1,//背景图片--当天气候background
    val conditionIconRes: Int = R.drawable.ic_sunny_9,//实时天气icon
    val hourlyForecast: List<HourlyForecastScreenState> = emptyList(),//逐小时天气list
    val dailyForecast: List<DailyForecastScreenState> = emptyList()//每日天气list
)

@RequiresApi(Build.VERSION_CODES.O)
data class HourlyForecastScreenState(
    val timeLabel: String = "",//时间
    val conditionLabel: String = "",//天气text
    val temperature: Float = 0f,//气温
    val precipitationChance: Float? = null,//降水率--可能为空
    val iconRes: Int = R.drawable.ic_sunny_9//天气icon
)
@RequiresApi(Build.VERSION_CODES.O)
data class DailyForecastScreenState(
    val dayLabel: String = "",//日期
    val sunrise: String = "",//日出时间--可能为空
    val sunset: String = "",//日落时间--可能为空
    val highTemperature: Float = 0f,//最高温
    val lowTemperature: Float = 0f,//最低温
    val iconDayRes: Int = R.drawable.ic_sunny_9,//day天气icon
    val iconNightRes: Int = R.drawable.ic_night_9,//night天气icon
    val conditionDayLabel: String = "",//day天气text
    val conditionNightLabel: String = "",//night天气text
    val humidity: Float = 0f//湿度
)

@RequiresApi(Build.VERSION_CODES.O)
fun sampleWeatherScreenState(): WeatherScreenState {
    val hourly = listOf(
        HourlyForecastScreenState("11:00", "\u5C0F\u96E8", 10f, 62f, R.drawable.ic_light_rain_2),
        HourlyForecastScreenState("12:00", "\u5C0F\u96E8", 10f, 55f, R.drawable.ic_light_rain_2),
        HourlyForecastScreenState("13:00", "\u5C0F\u96E8", 10f, 70f, R.drawable.ic_light_rain_2),
        HourlyForecastScreenState("14:00", "\u5C0F\u96E8", 10f, 71f, R.drawable.ic_light_rain_2),
        HourlyForecastScreenState("15:00", "\u5C0F\u96E8", 10f, 75f, R.drawable.ic_light_rain_2),
        HourlyForecastScreenState("16:00", "\u5C0F\u96E8", 10f, 68f, R.drawable.ic_light_rain_2)
    )
    val daily = listOf(
        DailyForecastScreenState("03/19", "06:31", "18:20", 20f,10f, R.drawable.ic_light_rain_2, R.drawable.ic_light_rain_2,"小雨","小雨",80f),
        DailyForecastScreenState("03/20", "06:31","18:20", 23f, 10f, R.drawable.ic_light_rain_2,R.drawable.ic_light_rain_2,"小雨","小雨",80f),
        DailyForecastScreenState("03/21", "06:31","18:20", 25f, 15f, R.drawable.ic_cloudy_1,R.drawable.ic_light_rain_2,"小雨","小雨",80f),
        DailyForecastScreenState("03/22", "06:31", "18:20",18f, 16f, R.drawable.ic_cloudy_1,R.drawable.ic_light_rain_2,"小雨","小雨",80f),
        DailyForecastScreenState("03/23", "06:31", "18:20",12f, 10f, R.drawable.ic_light_rain_2,R.drawable.ic_light_rain_2,"小雨","小雨",80f)
    )
    return WeatherScreenState(
        currentTemperature = 9f,
        conditionLabel = "\u5C0F\u96E8",
        highTemperature = 10f,
        lowTemperature = 8f,
        feelsLikeTemperature = 5f,
        backgroundRes = R.drawable.bg_rain_2,
        conditionIconRes = R.drawable.ic_light_rain_2,
        hourlyForecast = hourly,
        dailyForecast = daily
    )
}
