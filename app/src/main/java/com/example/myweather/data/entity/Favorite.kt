package com.example.myweather.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite")
data class Favorite(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val lon: String,
    val lat: String,
    val name: String,
    val adm2: String,
    val adm1: String,
    val country: String,
    val sort_order: Int = 0,
    val isCurrentLocation: Int = 0
)
