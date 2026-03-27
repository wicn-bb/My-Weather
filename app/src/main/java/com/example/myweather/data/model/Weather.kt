package com.example.myweather.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Weather(
    val realtime: RealtimeResponse.Now,
    val daily: List<DailyResponse.Daily>,
    val hourly: List<HourlyResponse.Hourly>,
)
