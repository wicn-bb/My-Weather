package com.example.myweather.ui.home

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myweather.WeatherApplication
import com.example.myweather.data.entity.Favorite
import com.example.myweather.data.model.Weather
import com.example.myweather.data.model.utils.toScreenState
import com.example.myweather.data.repository.SearRepository
import com.example.myweather.data.repository.TAG
import com.example.myweather.data.repository.WeaRepository
import com.example.myweather.widget.model.WidgetModelRepository
import com.example.myweather.widget.model.WidgetState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.internal.readJson

@RequiresApi(Build.VERSION_CODES.O)
class WeatherViewModel(
    private val searchRepository: SearRepository,
    private val weatherRepository: WeaRepository,
    private val widgetModelRepository: WidgetModelRepository
) : ViewModel() {
    //loadingState
    private val loadingState = MutableStateFlow<LoadingState>(LoadingState.LOADING)
    //初始化数据
    val initialWeatherData= runBlocking {
        weatherRepository.getCachedWeather().firstOrNull() ?: emptyList()
    }
    val initialFavoriteData = runBlocking {
        searchRepository.observeFavorites().firstOrNull() ?: emptyList()
    }
    val initialWeatherUiState = runBlocking {
        val cacheMap = initialWeatherData.associateBy { it.favoriteId }
        WeatherUiState(
            loadingState = LoadingState.LOADING,
            pages =initialFavoriteData.map { favorite ->
                val cached = cacheMap[favorite.id]
                FavoriteWeatherPage(
                    favoriteId = favorite.id,
                    cityName = favorite.name,
                    locationLabel = "",
                    weather = cached?.weather,
                    cachedAtEpochMillis = cached?.cachedAtEpochMillis
                )

            }
        )
    }
    //观察favorite表数据
    private val favorites = searchRepository.observeFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = initialFavoriteData
        )
    //SQLite中的缓存数据-单一可靠数据源
    private val weatherCaches = weatherRepository.getCachedWeather()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = initialWeatherData
        )
    //响应更新uiState
    val uiState: StateFlow<WeatherUiState> = combine(
        loadingState,
        favorites,
        weatherCaches
    ) { currentLoadingState, favoriteCities, caches ->
        val cacheMap = caches.associateBy { it.favoriteId }
        WeatherUiState(
            loadingState = currentLoadingState,
            pages = favoriteCities.map { favorite ->
                val cached = cacheMap[favorite.id]
                FavoriteWeatherPage(
                    favoriteId = favorite.id,
                    cityName = favorite.name,
                    locationLabel = listOf(favorite.adm2, favorite.adm1, favorite.country)
                        .filter { it.isNotBlank() }
                        .joinToString(", "),
                    weather = cached?.weather,
                    cachedAtEpochMillis = cached?.cachedAtEpochMillis
                )
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = initialWeatherUiState
    )

    init {
        viewModelScope.launch {
            favorites.collect { favoriteCities ->
                if (favoriteCities.isEmpty()) {
                    loadingState.value = LoadingState.SUCCESS//favorite表中无数据
                } else {
                    //更新weather数据
                    refreshMissingOrExpiredFavorites(favoriteCities)
                }
            }
        }
        viewModelScope.launch {
            weatherCaches.collect { caches ->
                //同步更新widget
                caches.forEach {
                    val screenState = it.weather.toScreenState()
                    widgetModelRepository.updateWidgetModelDataForFavoriteCity(
                        favoriteId = it.favoriteId,
                        conditionLabel = screenState.conditionLabel,
                        currentTemperature = screenState.currentTemperature,
                        conditionIconRes = screenState.conditionIconRes
                    )
                }
            }
        }
    }

    //手动刷新单个数据页
    fun refreshFavoriteWeather(favoriteId: Int) {
        viewModelScope.launch {
            loadingState.value = LoadingState.LOADING
            val favorite = favorites.value.firstOrNull { it.id == favoriteId } ?: return@launch
            try {
                refreshFavoriteInternal(favorite, force = true)
                loadingState.value = LoadingState.SUCCESS
            } catch (e: Exception) {
                loadingState.value = LoadingState.ERROR("网络请求失败")
            }
        }
    }

    //刷新全部数据页
    fun refreshAllWeather() {
        viewModelScope.launch {
            val favoriteCities = favorites.value
            if (favoriteCities.isEmpty()) {
                loadingState.value = LoadingState.SUCCESS
                return@launch
            }
            loadingState.value = LoadingState.LOADING
            favoriteCities.forEach { favorite ->
                refreshFavoriteInternal(favorite, force = true)
            }
            if (loadingState.value == LoadingState.LOADING) {
                loadingState.value = LoadingState.SUCCESS
            }
        }
    }

    //刷新无效数据
    private suspend fun refreshMissingOrExpiredFavorites(favoriteCities: List<Favorite>) {
        val needsRefresh = favoriteCities.filter { favorite ->
            !weatherRepository.isExitedAndCacheNotExpired(favorite.id)
        }
        if (needsRefresh.isEmpty()) {
            loadingState.value = LoadingState.SUCCESS
            return
        }
        //刷新数据
        loadingState.value = LoadingState.LOADING
        try {
            needsRefresh.forEach { favorite ->
                refreshFavoriteInternal(favorite, force = false)
            }
            loadingState.value = LoadingState.SUCCESS
        } catch (e: Exception) {
            loadingState.value = LoadingState.ERROR("网络请求失败")
        }

    }
    private suspend fun refreshFavoriteInternal(favorite: Favorite, force: Boolean) {
        //判断是否强制刷新
        if (!force && weatherRepository.isExitedAndCacheNotExpired(favorite.id)) {
            return
        }
        try {
            weatherRepository.getNetworkWeatherResource(
                lng = favorite.lon,
                lat = favorite.lat,
                favoriteId = favorite.id
            )
        }  catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG,e.message.toString())
            throw e
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as WeatherApplication).container
                WeatherViewModel(
                    searchRepository = container.searchRepository,
                    weatherRepository = container.weatherRepository,
                    widgetModelRepository = container.widgetModelRepository
                )
            }
        }
    }
}
//uiState
data class WeatherUiState(
    val loadingState: LoadingState = LoadingState.LOADING,//加载状态
    val pages: List<FavoriteWeatherPage> = emptyList()//weather数据
)
//当前页数据
@RequiresApi(Build.VERSION_CODES.O)
data class FavoriteWeatherPage(
    val favoriteId: Int,
    val cityName: String,
    val locationLabel: String,
    val weather: Weather?,
    val cachedAtEpochMillis: Long? = null
) {
    val screenState: WeatherScreenState?
        get() = weather?.toScreenState()
}

sealed interface LoadingState {
    data object LOADING : LoadingState//加载中-转圈
    data object SUCCESS : LoadingState//加载成功
    data class ERROR(val message: String) : LoadingState
}