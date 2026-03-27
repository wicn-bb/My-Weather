package com.example.myweather.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.myweather.data.entity.Favorite
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite ORDER BY isCurrentLocation DESC, sort_order, id")
    fun observeFavorites(): Flow<List<Favorite>>

    @Query("SELECT * FROM favorite WHERE id = :favoriteId LIMIT 1")
    fun observeFavoriteById(favoriteId: Int): Flow<Favorite?>

    @Query("SELECT COUNT(*) FROM favorite")
    fun observeFavoriteCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM favorite")
    suspend fun getFavoriteCount(): Int

    @Query("SELECT * FROM favorite WHERE isCurrentLocation = 1 LIMIT 1")
    suspend fun getCurrentLocationFavorite(): Favorite?

    @Query("SELECT COALESCE(MAX(sort_order), 0) + 1 FROM favorite")
    suspend fun getNextSortOrder(): Int

    @Query("SELECT * FROM favorite ORDER BY isCurrentLocation DESC, sort_order, id")
    suspend fun getFavorites(): List<Favorite>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: Favorite)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateFavorite(favorite: Favorite)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateFavorites(favorites: List<Favorite>)

    @Query("DELETE FROM favorite WHERE id = :favoriteId")
    suspend fun deleteById(favoriteId: Int)

    @Transaction
    suspend fun insertAtEnd(favorite: Favorite) {
        insert(favorite.copy(sort_order = getNextSortOrder()))
    }

    @Transaction
    suspend fun upsertCurrentLocation(favorite: Favorite) {
        val currentLocationFavorite = getCurrentLocationFavorite()
        if (currentLocationFavorite != null) {
            updateFavorite(
                favorite.copy(id = currentLocationFavorite.id)
            )
        } else {
            insert(favorite.copy(isCurrentLocation = 1))
        }
    }

    @Transaction
    suspend fun deleteAndReorder(favoriteId: Int) {
        val remainingFavorites = getFavorites().filterNot { it.id == favoriteId }

        val num = getFavoriteCount()
        if (num <= 1) {
            throw IllegalStateException("至少保留一个关注城市")
        }
        deleteById(favoriteId)

        val currentLocationFavorite = remainingFavorites.firstOrNull { it.isCurrentLocation == 1 }
        val normalFavorites = remainingFavorites.filterNot { it.isCurrentLocation == 1 }
        val orderedFavorites = buildList {
            if (currentLocationFavorite != null) {
                add(currentLocationFavorite)
            }
            addAll(normalFavorites)
        }

        val updatedFavorites = orderedFavorites.mapIndexedNotNull { index, favorite ->
            val newSortOrder = if (favorite.isCurrentLocation == 1) 0 else index
            if (favorite.sort_order == newSortOrder) {
                null
            } else {
                favorite.copy(sort_order = newSortOrder)
            }
        }

        if (updatedFavorites.isNotEmpty()) {
            updateFavorites(updatedFavorites)
        }
    }

    @Transaction
    suspend fun reorderFavorites(orderedIds: List<Int>) {
        val currentFavorites = getFavorites()
        if (currentFavorites.isEmpty()) return

        val currentLocationFavorite = currentFavorites.firstOrNull { it.isCurrentLocation == 1 }
        val normalFavorites = currentFavorites.filterNot { it.isCurrentLocation == 1 }
        val favoriteById = normalFavorites.associateBy { it.id }
        val usedIds = LinkedHashSet<Int>()
        val reorderedFavorites = buildList {
            orderedIds.forEach { id ->
                val favorite = favoriteById[id]
                if (favorite != null && usedIds.add(id)) {
                    add(favorite)
                }
            }
            normalFavorites.forEach { favorite ->
                if (usedIds.add(favorite.id)) {
                    add(favorite)
                }
            }
        }

        val finalFavorites = buildList {
            if (currentLocationFavorite != null) {
                add(currentLocationFavorite)
            }
            addAll(reorderedFavorites)
        }

        val updatedFavorites = finalFavorites.mapIndexedNotNull { index, favorite ->
            val newSortOrder = if (favorite.isCurrentLocation == 1) 0 else index
            if (favorite.sort_order == newSortOrder) {
                null
            } else {
                favorite.copy(sort_order = newSortOrder)
            }
        }

        if (updatedFavorites.isNotEmpty()) {
            updateFavorites(updatedFavorites)
        }
    }
}
