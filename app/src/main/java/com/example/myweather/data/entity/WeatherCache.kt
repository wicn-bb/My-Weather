package com.example.myweather.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")//不使用物理外键，用逻辑外键
data class WeatherCache(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "favorite_id")//对应favorite表id
    val favoriteId: Int,
    @ColumnInfo(name = "weather_json")
    val weatherJson: String,
    @ColumnInfo(name = "cached_at_epoch_millis")//TODO：缓存失效时间，后续拆分weather，保存多个失效时间
    val cachedAtEpochMillis: Long
)
