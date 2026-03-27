package com.example.myweather.data.model

import androidx.room.Entity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchDetailLocationResponse(
    val code: String,
    @SerialName("location") val details: List<LocationDetail>
) {
}

@Serializable
data class LocationDetail(
    val lon: String,
    val lat: String,
    val name: String,
    val adm2: String,
    val adm1: String,
    val country: String
)
