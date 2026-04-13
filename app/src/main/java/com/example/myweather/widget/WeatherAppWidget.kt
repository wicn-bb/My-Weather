package com.example.myweather.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Box
import com.example.myweather.MainActivity
import com.example.myweather.widget.model.WidgetModel
import com.example.myweather.widget.model.WidgetModelRepository
import com.example.myweather.widget.model.WidgetState
import com.example.myweather.widget.ui.FavoriteWeather
import com.example.myweather.widget.ui.ZeroState

class WeatherAppWidget : GlanceAppWidget() {//TODO：向微件选择器添加预览
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val repository = WidgetModelRepository.get(context)
        provideContent {
            GlanceTheme {
                Content(repository, widgetId)
            }
        }
    }

    @Composable
    private fun Content(repository: WidgetModelRepository, widgetId: Int) {
        val state = repository.loadState(widgetId).collectAsState(initial = WidgetState.Loading).value
        when (state) {//TODO：默认使用 sort_order 最小的location
            is WidgetState.Empty -> ZeroState(widgetId)
            is WidgetState.Loading -> Box {}
            is WidgetModel -> FavoriteWeather(
                widgetScreenState = state,
                onClick = actionStartActivity<MainActivity>()//TODO：任务栈问题
                //TODO：这里可以利用Intent传递城市参数，在MainActivity中解析参数，在把参数传给navHost，从而跳转到Pager的指定页
            )
        }
    }
}
