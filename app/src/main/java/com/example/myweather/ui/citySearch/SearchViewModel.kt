package com.example.myweather.ui.citySearch

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myweather.WeatherApplication
import com.example.myweather.data.entity.Favorite
import com.example.myweather.data.model.LocationDetail
import com.example.myweather.data.model.utils.toFavorite
import com.example.myweather.data.repository.PreferRepository
import com.example.myweather.data.repository.SearRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

private const val TAG_SEARCHREPO= "SearchRepository"
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val searchRepository: SearRepository,
    private val preferencesRepository: PreferRepository
) : ViewModel() {
    //观察searchError消息
    private val errorMessage = MutableStateFlow<String?>(null)
    //观察error消息
    private val favoriteErrorMessage = MutableStateFlow<String?>(null)
    //观察搜索keyword
    private val searchKeyword = MutableStateFlow("")
    //观察favorite列表
    private val cachedFavoriteList = runBlocking {
        searchRepository.observeFavorites().firstOrNull() ?: emptyList()
    }
    private val favorites = searchRepository.observeFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = cachedFavoriteList
        )
    //观察suggestedCities列表
    private val suggestedCities: StateFlow<List<LocationDetail>> = searchRepository.suggestedCities
    init {
        searchKeyword
            .map { it.trim() }
            .distinctUntilChanged()
            .mapLatest { searchKeyword ->
                if (searchKeyword.isBlank()) {
                    searchRepository.clearSuggestions()
                    errorMessage.value = null
                } else {
                    try {
                        searchRepository.searchCities(searchKeyword)
                        errorMessage.value = null
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        errorMessage.value = e.message
                        searchRepository.clearSuggestions()
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    val uiState: StateFlow<SearchUiState> = combine(
        searchKeyword,
        suggestedCities,
        favorites,
        errorMessage,
        favoriteErrorMessage
    ) { keyword, suggestedCities, favoriteCities, currentDeleteMessage, favoriteErrorMessage ->
        SearchUiState(
            searchKeyword = keyword,
            suggestedCities = suggestedCities,
            favoriteList = favoriteCities,
            searchErrorMessage = currentDeleteMessage,
            favoriteErrorMessage = favoriteErrorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = SearchUiState(favoriteList = cachedFavoriteList)
    )
    //更新search内容
    fun updateSearchKeyword(newValue: String) {
        searchKeyword.value = newValue.trim()
    }
    //TODO：不允许重复添加
    //TODO:不应该使用proto DataStore，每次调用方法都会新建一个proto替换旧的。应该改用Preferences DataStore或者修改切换配置的代码
    //新增收藏的city
    fun insertCityDetail(city: LocationDetail) {
        viewModelScope.launch {
            //向favorite表末尾插入数据--不指定sort_order//TODO：排序时才会显式指定order次序
            searchRepository.insert(city.toFavorite())
            //修改默认配置
            preferencesRepository.completeOnboarding()
            //清空搜索框文字
            updateSearchKeyword("")
        }
    }
    //新增/更新当前Location//TODO：删除当前Location
    fun insertCurrentLocation(lon: String, lat: String) {
        viewModelScope.launch {
            try {
                searchRepository.upsertCurrentLocation(lon, lat)
                //修改默认配置
                preferencesRepository.completeOnboarding()
            }catch (e: Exception) {
                Log.d("SearchRepository","当前位置添加失败")
                favoriteErrorMessage.value = e.message ?: "当前位置添加失败"
            }
        }
    }
    //删除收藏的城市//TODO:同时删除缓存的天气信息
    fun deleteFavorite(favorite: Favorite) {
        viewModelScope.launch {
            try {
                searchRepository.deleteAndReorder(favorite.id)
            } catch (e: Exception) {
                favoriteErrorMessage.value = e.message
            }
        }
    }
    //清空error消息
    fun updateDeleteMessage() {
        favoriteErrorMessage.value = null
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WeatherApplication
                SearchViewModel(
                    searchRepository = application.container.searchRepository,
                    preferencesRepository = application.container.preferencesRepository
                )
            }
        }
    }
}

data class SearchUiState(
    val searchKeyword: String = "",
    val suggestedCities: List<LocationDetail> = emptyList(),
    val favoriteList: List<Favorite> = emptyList(),
    val searchErrorMessage: String? = null,
    val favoriteErrorMessage: String? = null
) {
    val isSearching: Boolean
        get() = searchKeyword.isNotBlank()

    val currentLocationFavorite: Favorite?
        get() = favoriteList.firstOrNull { it.isCurrentLocation == 1 }

    val normalFavoriteList: List<Favorite>
        get() = favoriteList.filterNot { it.isCurrentLocation == 1 }
}