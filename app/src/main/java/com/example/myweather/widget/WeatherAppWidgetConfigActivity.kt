package com.example.myweather.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.myweather.MainActivity
import com.example.myweather.R
import com.example.myweather.WeatherApplication
import com.example.myweather.WeatherTopAppBar
import com.example.myweather.data.entity.Favorite
import com.example.myweather.data.model.utils.toScreenState
import com.example.myweather.data.repository.SearchRepository
import com.example.myweather.data.repository.WeatherRepository
import com.example.myweather.ui.theme.MyWeatherTheme
import com.example.myweather.widget.model.WidgetModel
import com.example.myweather.widget.model.WidgetModelRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WeatherAppWidgetConfigActivity : ComponentActivity() {
    private val widgetModelRepository: WidgetModelRepository by lazy(LazyThreadSafetyMode.NONE) {
        WidgetModelRepository.get(applicationContext)
    }
    private val widgetJson: Json by lazy(LazyThreadSafetyMode.NONE) {
        Json { ignoreUnknownKeys = true }
    }
    private val searchRepository: SearchRepository by lazy(LazyThreadSafetyMode.NONE) {
        (application as WeatherApplication).container.searchRepository
    }
    private val weatherRepository: WeatherRepository by lazy(LazyThreadSafetyMode.NONE) {
        (application as WeatherApplication).container.weatherRepository
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {//appWidgetId为空：退出
            finish()
            return
        }
        //配置activity必须返回 result 和 appWidgetId
        setResult(
            RESULT_CANCELED,//result
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)//appWidgetId
        )
        // 首先将 result 设为 canceled，
        // 这样，如果用户在到达末尾之前退出 activity，系统会通知微件宿主配置已取消，宿主不会添加微件。

        enableEdgeToEdge()
        setContent {
            val favorites by searchRepository.observeFavorites().collectAsState(initial = emptyList())
            val cachedWeather by weatherRepository.getCachedWeather().collectAsState(initial = emptyList())

            MyWeatherTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        WeatherTopAppBar( title = getString(R.string.menu) )
                    }
                ) { innerPadding ->
                    if (favorites.isEmpty()) {
                        EmptyFavoriteState(
                            modifier = Modifier.padding(innerPadding),
                            onOpenApp = {
                                startActivity(Intent(this, MainActivity::class.java))
                            }
                        )
                    } else {
                        FavoritePicker(
                            favorites = favorites,
                            modifier = Modifier.padding(innerPadding),
                            onFavoriteClick = { favorite ->
                                lifecycleScope.launch {
                                    val state = cachedWeather
                                        .firstOrNull { it.favoriteId == favorite.id }
                                        ?.weather?.toScreenState()

                                    widgetModelRepository.createOrUpdate(
                                        WidgetModel(
                                            widgetId = appWidgetId,
                                            favoriteCityId = favorite.id,
                                            cityName = favorite.name,
                                            locationLabel = listOf(favorite.adm2,favorite.adm1,favorite.country)
                                                .filter { it.isNotBlank() }
                                                .joinToString { ", " },
                                            conditionLabel = state?.conditionLabel ?: "",
                                            currentTemperature = state?.currentTemperature ?: 0f,
                                            conditionIconRes = state?.conditionIconRes ?: R.drawable.ic_sunny_9
                                        )
                                    )

                                    setResult(
                                        RESULT_OK,
                                        Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                                    )//设置 result 为 ok
                                    finish()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritePicker(
    favorites: List<Favorite>,
    modifier: Modifier = Modifier,
    onFavoriteClick: (Favorite) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = favorites, key = { it.id }) { favorite ->
            FavoriteItem(
                favorite = favorite,
                onClick = { onFavoriteClick(favorite) }
            )
        }
    }
}

@Composable
private fun FavoriteItem(
    favorite: Favorite,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .height(80.dp)
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        onClick = onClick
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = favorite.name,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = listOf(favorite.adm2, favorite.adm1, favorite.country)
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
            )
        }
    }
}

@Composable
private fun EmptyFavoriteState(
    modifier: Modifier = Modifier,
    onOpenApp: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No saved cities yet.",
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Add a city in the app first, ")
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "then come back to pin a widget.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onOpenApp) {
            Text(text = "Open app")
        }
    }
}

@Preview
@Composable
fun EmptyFavoriteStatePreview() {
    EmptyFavoriteState(onOpenApp = {})
}

@Preview
@Composable
fun FavoriteItemPreview() {
    FavoriteItem(favorite = Favorite(lon = "123", lat = "123", name = "name", adm2 = "adm2", adm1 = "adm1", country = "country"),onClick = {})
}