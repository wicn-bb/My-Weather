package com.example.myweather.widget.model

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WidgetModelDao {
    @Query("SELECT * FROM widget_model WHERE widgetId = :widgetId")
    fun loadWidgetModel(widgetId: Int): Flow<WidgetModel?>

    @Upsert
    suspend fun upsert(model: WidgetModel)

    @Query("DELETE FROM widget_model WHERE widgetId NOT IN (:widgetIds)")
    suspend fun deleteNotIn(widgetIds: List<Int>)

    @Update
    suspend fun update(widget: WidgetModel)

    @Query("SELECT * FROM widget_model WHERE favorite_city_id = :favoriteId")
    suspend fun getWidgetModelsByFavoriteId(favoriteId: Int): List<WidgetModel>
}
