package com.example.myweather.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RealtimeResponse(
    val code: String,
    val now: Now
) {
    @Serializable
    data class Now(
        val temp: Float,//温度
        val icon: String,//天气图标代码
        val text: String,//天气状况-文字描述
        val feelsLike: Float//体感温度
    )
}
