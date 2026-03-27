package com.example.myweather.data.model

import java.time.LocalDate
import java.time.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class DailyResponse(
    val code: String,
    val daily: List<Daily>
) {
    @Serializable
    data class Daily(
        val fxDate: String,
        val sunrise: String? = "--",
        val sunset: String? = "--",
        val tempMax: Float,
        val tempMin: Float,
        val iconDay: String,
        val textDay: String,
        val iconNight: String,
        val textNight: String,
        val humidity: Float,
        val uvIndex: Int,
        val windDirDay: String,
        val windScaleDay: String
    )
}
