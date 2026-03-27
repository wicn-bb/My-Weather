package com.example.myweather.ui.navigation

import android.R.attr.name
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Companion.Left
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.myweather.ui.citySearch.CitySearchScreen
import com.example.myweather.ui.detail.DetailScreen
import com.example.myweather.ui.detail.DetailViewModel
import com.example.myweather.ui.detail.PassingArgs
import com.example.myweather.ui.home.WeatherScreen
import kotlinx.serialization.Serializable

sealed interface WeatherDestination {
    @Serializable
    data class Detail(val favoriteId: Int, val dailyIndex: Int, val name: String) : WeatherDestination
    @Serializable
    data object Home : WeatherDestination
    @Serializable
    data object City : WeatherDestination
}

private const val SELECTED_FAVORITE_ID_KEY = "selectedFavoriteId"

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startViewModel: AppStartViewModel = viewModel(factory = AppStartViewModel.Factory)
) {
    val uiState by startViewModel.uiState.collectAsState()

    //如果使用Home(id = favoriteId)，切页时是重新创建了一个新的 Home 目的地
    //会导致backStack栈堆积
    //解决方法：1.使用全局viewModel传递参数favoriteId，2.使用savedStateHandle保存状态
    //TODO:应该把conditional navigation修改成额外的屏幕，而不是复用WeatherDestination.City。
    // Home是固定的起始屏幕，不应该变化
    NavHost(
        navController = navController,
        startDestination = uiState.startDestination,
        modifier = modifier
    ) {
        composable<WeatherDestination.Home>(//navigation动画
            enterTransition = {
                //将内容向左偏移其宽度的1/3，向右滑动
                //tween(durationMillis = 200)--线性时间动画，匀速，时间可控
                slideInHorizontally(animationSpec = tween(durationMillis = 200)) { fullWidth ->
                    -fullWidth / 3
                } + fadeIn(animationSpec = tween(durationMillis = 200))//同时淡入
            },
            exitTransition = {
                //水平滑出，弹簧效果
                slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessHigh)) {
                    200//结束位置=向右偏移200
                } + fadeOut()//同时淡出
            }
        ) { backStackEntry ->
            val selectedFavoriteId by backStackEntry.savedStateHandle
                .getStateFlow(SELECTED_FAVORITE_ID_KEY, -1)
                .collectAsState()
            WeatherScreen(
                navigateToCitySearch = { navController.navigate(route = WeatherDestination.City) },
                navigateToDetail = { favoriteId, dailyIndex, name ->
                    navController.navigate(
                        route = WeatherDestination.Detail(
                            favoriteId = favoriteId,
                            dailyIndex = dailyIndex,
                            name = name
                        )
                    )
                },
                selectedFavoriteId = selectedFavoriteId.takeIf { it >= 0 },
                onFavoritePageConsumed = {
                    backStackEntry.savedStateHandle[SELECTED_FAVORITE_ID_KEY] = -1
                }
            )
        }

        composable<WeatherDestination.City>(
            enterTransition = {
                slideInHorizontally(animationSpec = tween(durationMillis = 200)) { fullWidth ->
                    -fullWidth / 3
                } + fadeIn(animationSpec = tween(durationMillis = 200))
            },
            exitTransition = {
                slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessHigh)) {
                    200
                } + fadeOut()
            }
        ) {
            val canNavigateBack = navController.previousBackStackEntry != null
            CitySearchScreen(
                onFavoriteClick = { favoriteId ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(SELECTED_FAVORITE_ID_KEY, favoriteId)
                    if (canNavigateBack) {
                        navController.popBackStack()
                    }
                },
                navigateBack = {
                    if (canNavigateBack) {
                        navController.popBackStack()
                    }
                },
                canNavigateBack = canNavigateBack
            )
        }

        composable<WeatherDestination.Detail>(
            enterTransition = {
                slideInHorizontally(animationSpec = tween(durationMillis = 200)) { fullWidth ->
                    -fullWidth / 3
                } + fadeIn(animationSpec = tween(durationMillis = 200))
            },
            exitTransition = {
                slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessHigh)) {
                    200
                } + fadeOut()
            }
        ) { backStackEntry ->
            val detail: WeatherDestination.Detail = backStackEntry.toRoute()
            val canNavigateBack = navController.previousBackStackEntry != null
            DetailScreen(
                canNavigateBack = canNavigateBack,
                navigateBack = {
                    if (canNavigateBack) {
                        navController.popBackStack()
                    }
                },
                idAndDailyIndex = PassingArgs(detail.favoriteId, detail.dailyIndex, detail.name)
            )
        }
    }
}
