package com.example.myweather.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myweather.WeatherApplication
import com.example.myweather.data.repository.PreferRepository
import com.example.myweather.data.repository.PreferencesRepository
import com.example.myweather.data.repository.SearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@RequiresApi(Build.VERSION_CODES.O)
class AppStartViewModel(
    private val preferencesRepository: PreferRepository
) : ViewModel() {
    private val initialPreferencesValue = runBlocking {
        preferencesRepository.observeCompletedFlow().first()
    }

    val uiState: StateFlow<AppStartUiState> = preferencesRepository.observeCompletedFlow()
        .map { hasCompleted ->
            val startDestination = if (hasCompleted) { WeatherDestination.Home }
            else { WeatherDestination.City }
            AppStartUiState(startDestination = startDestination)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = AppStartUiState(
                startDestination = if (initialPreferencesValue) { WeatherDestination.Home }
                    else { WeatherDestination.City }
            )
        )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                            as WeatherApplication
                AppStartViewModel(
                    preferencesRepository = application.container.preferencesRepository
                )
            }
        }
    }
}

data class AppStartUiState(
    val startDestination: WeatherDestination
)