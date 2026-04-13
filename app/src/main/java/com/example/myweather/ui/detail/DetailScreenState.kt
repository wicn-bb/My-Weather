package com.example.myweather.ui.detail

import com.example.myweather.R

data class DetailScreenState(
    val dayLabel: String = "",//日期
    val locationLabel: String = "",//地址
    val sunrise: String = "--",//日出
    val sunset: String = "--",//日落
    val highTemperature: Float = 0f,//高温
    val lowTemperature: Float = 0f,//低温
    val iconDayRes: Int? = null,//day天气icon
    val iconNightRes: Int? = null,//night天气icon
    val backgroundRes: Int? = null,
    val conditionLabel: String = "",//天气text
    val humidity: Float = 0f,//湿度
    val uvIndex: Int = 0,//紫外线强度
    val windDirDay: String = "",//风向
    val windScaleDay: String = ""//风力
)

fun sampleDetailScreenState(): DetailScreenState = DetailScreenState(
    dayLabel = "03/24",
    locationLabel = "北京",
    sunrise = "06:13",
    sunset = "18:30",
    highTemperature = 19f,
    lowTemperature = 11f,
    iconDayRes = R.drawable.ic_sunny_9,
    iconNightRes = R.drawable.ic_night_9,
    backgroundRes = R.drawable.bg_sunny_1,
    conditionLabel = "多云转晴",
    humidity = 48f,
    uvIndex = 4,
    windDirDay = "西南风",
    windScaleDay = "2"
)
