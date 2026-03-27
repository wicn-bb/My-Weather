package com.example.myweather.widget.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myweather.data.entity.Favorite
import kotlinx.serialization.Serializable

sealed interface WidgetState {
    object Empty : WidgetState
    object Loading : WidgetState
}

@Entity(
    tableName = "widget_model",
    indices = [//索引
        Index(value = ["favorite_city_id"]),
        Index(value = ["widgetId"])
    ],
    foreignKeys = [
        ForeignKey(//外键
            entity = Favorite::class,
            parentColumns = ["id"],//Favorite为父表
            childColumns = ["favorite_city_id"],//WidgetModel为子表
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WidgetModel(
    @PrimaryKey val widgetId: Int,
    @ColumnInfo(name = "favorite_city_id")
    val favoriteCityId: Int,
    val cityName: String,
    val locationLabel: String,
    val conditionLabel: String,
    val currentTemperature: Float?,
    val conditionIconRes: Int
) : WidgetState
