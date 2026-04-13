package com.example.myweather.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.myweather.data.entity.WeatherCache
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache ORDER BY favorite_id ASC")
    fun getAll(): List<WeatherCache>
    @Query("SELECT * FROM weather_cache ORDER BY favorite_id ASC")
    fun observeAll(): Flow<List<WeatherCache>>

    @Query("SELECT * FROM weather_cache WHERE favorite_id = :favoriteId LIMIT 1")
    suspend fun getByFavoriteId(favoriteId: Int): WeatherCache?

    @Query("SELECT * FROM weather_cache WHERE favorite_id = :favoriteId LIMIT 1")
    fun observeByFavoriteId(favoriteId: Int): Flow<WeatherCache?>

    @Transaction
    suspend fun upsert(cache: WeatherCache) {
        val result = getByFavoriteId(cache.favoriteId)
        if (result == null) {
            insert(cache)//插入
        } else {
            update(cache.copy(id = result.id))//更新
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: WeatherCache)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(cache: WeatherCache)


    @Query("DELETE FROM weather_cache WHERE favorite_id = :favoriteId")
    suspend fun deleteByFavoriteId(favoriteId: Int)
}
