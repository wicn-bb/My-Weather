package com.example.myweather

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myweather.fake.FakePreferencesRepository
import com.example.myweather.ui.navigation.AppStartViewModel
import com.example.myweather.ui.navigation.WeatherDestination
import com.example.myweather.ui.navigation.WeatherNavHost
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OneTimeFlowTest {
    @get: Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()
    private lateinit var navController: TestNavHostController
    private fun setWeatherNavHost(
        preferencesRepository: FakePreferencesRepository
    ) {
        // AppStartViewModel 应该定义在测试方法内部。
        // 如果定义成类属性，只创建一次，多个测试之间可能互相污染状态
        val appStartViewModel = AppStartViewModel(preferencesRepository)

        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            WeatherNavHost(navController = navController,startViewModel = appStartViewModel)
        }
    }

    @Test
    fun appStartViewModel_firstRun_navigateToCity() {
        val preferencesRepository = FakePreferencesRepository(initialCompleted = false)

        setWeatherNavHost(preferencesRepository)
        // setContent后立刻断言导航结果，可能会有组合/导航尚未完成的问题
        // 使用 composeTestRule.runOnIdle{assertEquals(...)} 这样断言发生在UI空闲时，更可靠
        composeTestRule.runOnIdle {
            assertEquals(
                WeatherDestination.City::class.qualifiedName,
                navController.currentBackStackEntry?.destination?.route
            )
        }
    }

    @Test
    fun appStartViewModel_notFirstRun_navigateToHome() {
        val preferencesRepository = FakePreferencesRepository(initialCompleted = true)

        setWeatherNavHost(preferencesRepository)

        composeTestRule.runOnIdle {
            assertEquals(
                WeatherDestination.Home::class.qualifiedName,
                navController.currentBackStackEntry?.destination?.route
            )
        }
    }
}
