package com.example.myweather.data.model

import kotlinx.serialization.Serializable

@Serializable
data class HourlyResponse(
    val code: String,
    val hourly: List<Hourly>
) {
    @Serializable
    data class Hourly(
        val fxTime: String,
        val temp: Float,
        val icon: String,
        val text: String,
        val pop: Float? = null
    )
}
