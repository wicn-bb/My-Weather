package com.example.myweather.ui.detail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myweather.WeatherApplication
import com.example.myweather.data.model.utils.toDetailScreenState
import com.example.myweather.data.repository.WeaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
@RequiresApi(Build.VERSION_CODES.O)
class DetailViewModel(
    private val weatherRepository: WeaRepository
) : ViewModel() {
    //TODO:savedStateHandle
    private val idAndDailyIndex = MutableStateFlow<PassingArgs?>(null)
    private val cachedWeatherEntry = idAndDailyIndex.flatMapLatest { args ->
        if (args != null) {
            weatherRepository.getCachedWeatherByFavoriteId(args.favoriteId)
        } else {
            flowOf(null)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = null
    )

    val uiState: StateFlow<DetailUiState> = combine(idAndDailyIndex,cachedWeatherEntry)
    { args,entry ->
        if (args != null && entry != null) {
            val dailyData = entry.weather.daily.getOrNull(args.dailyIndex)
                ?.toDetailScreenState(args.name) ?: null//TODO:直接传name参数可以减少一次sql查库，不传参数用sql也可以
            DetailUiState(detailScreenState = dailyData)
        } else {
            DetailUiState()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = DetailUiState()
    )

    fun setIdAndDailyIndexData(args: PassingArgs) {
        if (idAndDailyIndex.value != args) {
            idAndDailyIndex.value = args
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WeatherApplication
                DetailViewModel(
                    weatherRepository = application.container.weatherRepository
                )
            }
        }
    }
}

data class DetailUiState(
    val detailScreenState: DetailScreenState? = null
)

data class PassingArgs(
    val favoriteId: Int,
    val dailyIndex: Int,
    val name: String
)