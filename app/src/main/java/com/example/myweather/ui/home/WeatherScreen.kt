package com.example.myweather.ui.home

import android.os.Build
import android.widget.Toast.LENGTH_SHORT
import android.widget.Toast.makeText
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myweather.WeatherTopAppBar
import com.example.myweather.ui.theme.MyWeatherTheme

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    navigateToCitySearch: () -> Unit,
    navigateToDetail: (favoriteId: Int, dailyIndex: Int, name: String) -> Unit,
    selectedFavoriteId: Int? = null,
    onFavoritePageConsumed: () -> Unit = {},
    viewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.Factory),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    val pagerState = rememberPagerState(pageCount = { uiState.pages.size })//当前页状态
    val currentPage = uiState.pages.getOrNull(pagerState.currentPage) //当前页数据

    val isRefreshing = uiState.loadingState == LoadingState.LOADING//全局加载状态

    //理论上currentPage != null
    //永远不会出现EmptyFavoritesContent

    // 数据缓存为null时，理论上currentPage.screenState 可能会等于 null
    // 可能会出现EmptyWeatherContent

    //全局状态：
    LaunchedEffect(uiState.pages.size) {
        if (uiState.pages.isNotEmpty() && pagerState.currentPage > uiState.pages.lastIndex) {
            pagerState.scrollToPage(uiState.pages.lastIndex)
        }
    }//页面滑动

    LaunchedEffect(selectedFavoriteId, uiState.pages.size) {
        val targetFavoriteId = selectedFavoriteId ?: return@LaunchedEffect
        val targetPageIndex = uiState.pages.indexOfFirst { it.favoriteId == targetFavoriteId }
        if (targetPageIndex >= 0 && targetPageIndex != pagerState.currentPage) {
            pagerState.scrollToPage(targetPageIndex)
        }
        onFavoritePageConsumed()
    }//页面跳转

    LaunchedEffect(uiState.loadingState) {
        val state = uiState.loadingState
        if (state is LoadingState.ERROR) {
            makeText(context, state.message, LENGTH_SHORT).show()
        }
    }//页面toast

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            WeatherTopAppBar(
                title = currentPage?.cityName ?: "天气",
                scrollBehavior = scrollBehavior,
                modifier = Modifier.fillMaxWidth(),
                onClick = navigateToCitySearch,
                canNavigateBack = false
            )
        }
    ) { innerPadding ->
        if (uiState.pages.isEmpty()) {
            EmptyFavoritesContent(
                contentPadding = innerPadding,
                onAddCity = navigateToCitySearch
            )
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    currentPage?.let { page ->
                        viewModel.refreshFavoriteWeather(page.favoriteId)
                    }
                }
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pageIndex ->
                    val page = uiState.pages[pageIndex]
                    val screenState = page.screenState
                    if (screenState != null) {
                        WeatherScreenContent(
                            screenState = screenState,
                            onDailyForecastClick = { dailyIndex ->
                                navigateToDetail(page.favoriteId, dailyIndex, currentPage?.cityName ?: "")
                            },
                            contentPadding = innerPadding
                        )
                    } else {
                        EmptyWeatherContent(
                            cityName = page.cityName,
                            locationLabel = page.locationLabel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFavoritesContent(
    contentPadding: PaddingValues,
    onAddCity: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("还没有关注城市", style = MaterialTheme.typography.titleLarge)
            Text(
                "先添加一个城市，首页就会显示对应天气。",
                textAlign = TextAlign.Center
            )
            Button(onClick = onAddCity) {
                Text("添加城市")
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun EmptyWeatherContent(
    cityName: String,
    locationLabel: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        WeatherBackground(backgroundRes = WeatherScreenState().backgroundRes)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = cityName,
                    color = Color.Black,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = if (locationLabel.isBlank()) "天气数据正在加载" else locationLabel,
                    color = Color.Black.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun WeatherScreenContent(
    screenState: WeatherScreenState,
    onDailyForecastClick: (dailyIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
) {
    Box(modifier = modifier.fillMaxSize()) {
        WeatherBackground(backgroundRes = screenState.backgroundRes)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = contentPadding.calculateTopPadding() + 16.dp,
                end = 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item { HeroSection(screenState = screenState) }
            item { HourlyForecastCard(hourlyForecast = screenState.hourlyForecast) }
            item { DailyForecastCard(dailyForecast = screenState.dailyForecast, onDayClick = onDailyForecastClick) }
        }
    }
}
@Composable
private fun WeatherBackground(
    backgroundRes: Int,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(backgroundRes),
            contentDescription = null,
            modifier = modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.10f),
                            Color.Black.copy(alpha = 0.05f),
                            Color.Black.copy(alpha = 0.12f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun HeroSection(
    screenState: WeatherScreenState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${screenState.currentTemperature.toInt()}°",
                color = Color.Black,
                fontSize = 64.sp,
                lineHeight = 64.sp,
                fontWeight = FontWeight.Light
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = screenState.conditionLabel,
                color = Color.Black.copy(alpha = 0.92f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "${screenState.highTemperature.toInt()}° / ${screenState.lowTemperature.toInt()}°  体感温度 ${screenState.feelsLikeTemperature.toInt()}°",
                color = Color.Black.copy(alpha = 0.84f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }
        Image(
            painter = painterResource(screenState.conditionIconRes),
            contentDescription = screenState.conditionLabel,
            modifier = Modifier
                .padding(start = 16.dp)
                .size(104.dp)
        )
    }
}

@Composable
private fun HourlyForecastCard(
    hourlyForecast: List<HourlyForecastScreenState>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.80f))
            .border(
                width = 1.dp,
                color = Color.Black.copy(alpha = 0.20f),
                shape = RoundedCornerShape(28.dp)
            ),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(hourlyForecast) { hour ->
                    HourlyForecastItem(hour = hour)
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastItem(
    hour: HourlyForecastScreenState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.width(42.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = hour.timeLabel,
            color = Color.Black.copy(alpha = 0.72f),
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.height(14.dp))
        Image(
            painter = painterResource(hour.iconRes),
            contentDescription = hour.conditionLabel,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "${hour.temperature.toInt()}°",
            color = Color.Black,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = hour.precipitationChance?.let { "${it.toInt()}%" } ?: "--",
            color = Color.Black.copy(alpha = 0.75f),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun DailyForecastCard(
    dailyForecast: List<DailyForecastScreenState>,
    onDayClick: (dailyIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.80f))
            .border(
                width = 1.dp,
                color = Color.Black.copy(alpha = 0.20f),
                shape = RoundedCornerShape(28.dp)
            ),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            dailyForecast.forEachIndexed { index, day ->
                DailyForecastRowItem(
                    day = day,
                    onClick = { onDayClick(index) }
                )
                if (index != dailyForecast.lastIndex) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.Black.copy(alpha = 0.12f))
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun DailyForecastRowItem(
    day: DailyForecastScreenState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = day.dayLabel,
            color = Color.Black,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Image(
            painter = painterResource(day.iconDayRes),
            contentDescription = day.conditionDayLabel,
            modifier = Modifier
                .padding(end = 18.dp)
                .size(24.dp)
        )
        Image(
            painter = painterResource(day.iconNightRes),
            contentDescription = day.conditionNightLabel,
            modifier = Modifier
                .padding(end = 18.dp)
                .size(24.dp)
        )
        Text(
            text = "${day.highTemperature.toInt()}° ${day.lowTemperature.toInt()}°",
            color = Color.Black,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(60.dp)
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeatherScreenPreview() {
    MyWeatherTheme {
        WeatherScreenContent(
            screenState = sampleWeatherScreenState(),
            onDailyForecastClick = {},
            contentPadding = PaddingValues(16.dp)
        )
    }
}
