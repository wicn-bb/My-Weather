package com.example.myweather.fake

import com.example.myweather.data.repository.PreferRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakePreferencesRepository(
    initialCompleted: Boolean
) : PreferRepository {

    private val completedState = MutableStateFlow(initialCompleted)

    override fun observeCompletedFlow(): Flow<Boolean> = completedState

    override suspend fun completeOnboarding() {
        completedState.value = true
    }
}