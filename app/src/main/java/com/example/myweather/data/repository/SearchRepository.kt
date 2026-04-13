package com.example.myweather.data.repository

import android.util.Log
import com.example.myweather.data.dao.FavoriteDao
import com.example.myweather.data.entity.Favorite
import com.example.myweather.data.model.LocationDetail
import com.example.myweather.data.model.utils.toFavorite
import com.example.myweather.data.network.WeatherApiService
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException

interface SearRepository {
    val suggestedCities: StateFlow<List<LocationDetail>>
    fun observeFavorites(): Flow<List<Favorite>>
    suspend fun getFavoritesSnapshot(): List<Favorite>
    suspend fun insert(favorite: Favorite)
    suspend fun upsertCurrentLocation(lon: String, lat: String)
    suspend fun deleteAndReorder(favoriteId: Int)
    suspend fun searchCities(keyword: String)
    fun clearSuggestions()
}

class SearchRepository(
    private val weatherApiService: WeatherApiService,//网络数据来源
    private val favoriteDao: FavoriteDao//本地数据来源-SQLite
) : SearRepository {
    //观察favorite
    override fun observeFavorites(): Flow<List<Favorite>> = favoriteDao.observeFavorites()
    override suspend fun getFavoritesSnapshot(): List<Favorite> = favoriteDao.getFavorites()
    //插入一行favorite
    override suspend fun insert(favorite: Favorite) = favoriteDao.insertAtEnd(favorite)
    //更新定位
    override suspend fun upsertCurrentLocation(lon: String, lat: String) {
        val coordinate = "$lon,$lat"
        try {
            val locationResults = weatherApiService.getLocationDetail(coordinate)
            if (locationResults.code == "200" && locationResults.details.isNotEmpty()) {
                val location = locationResults.details.first()
                favoriteDao.upsertCurrentLocation(
                    location.toFavorite().copy(isCurrentLocation = 1)
                )
            } else {
                throw IllegalStateException("当前定位城市解析失败")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            throw IllegalStateException(
                if (e.code() == 400) {
                    "当前定位不可用"
                } else {
                    "当前定位城市解析失败"
                }
            )
        } catch (e: IOException) {
            throw IllegalStateException("网络异常，请稍后重试")
        } catch (e: Exception) {
            throw IllegalStateException(e.message)
        }
    }
    //删除一行favorite
    override suspend fun deleteAndReorder(favoriteId: Int) = favoriteDao.deleteAndReorder(favoriteId)
    //搜索城市名称
    private val _suggestedCities = MutableStateFlow<List<LocationDetail>>(emptyList())
    override val suggestedCities: StateFlow<List<LocationDetail>> = _suggestedCities.asStateFlow()

    override fun clearSuggestions() {
        _suggestedCities.value = emptyList()
    }

    override suspend fun searchCities(keyword: String) {
        val normalized = keyword.trim()
        if (normalized.isBlank()) {
            _suggestedCities.value = emptyList()
            return
        }

        val response = try {
            weatherApiService.getLocationDetail(keyword)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 400) {
                throw IllegalStateException("请输入更完整的城市名")
            } else {
                throw IllegalStateException("搜索失败，请稍后重试")
            }
        } catch (e: IOException) {
            throw IllegalStateException("网络异常，请检查连接后重试")
        } catch (e: Exception) {
            throw IllegalStateException("搜索失败，请稍后重试")
        }

        if (response.code != "200") {
            Log.d(TAG,"location code=${response.code}")
            throw IllegalStateException("搜索失败，请稍后重试")
        }
        _suggestedCities.value = response.details
    }
}
