package com.example.myweather.widget.model

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import com.example.myweather.data.database.FavoriteDatabase
import com.example.myweather.widget.WeatherAppWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class WidgetModelRepository private constructor(//TODO：注入部分待修改
    private val appContext: Context,
    private val widgetModelDao: WidgetModelDao
) {
    //新增WidgetModel
    suspend fun createOrUpdate(model: WidgetModel) {
        widgetModelDao.upsert(model)
        WeatherAppWidget().updateAll(appContext)//发送update广播，更新 widgetId = it 的 widget
    }

    //加载WidgetState
    fun loadState(widgetId: Int): Flow<WidgetState> {
        return widgetModelDao.loadWidgetModel(widgetId)
            .map { it ?: WidgetState.Empty }
            .distinctUntilChanged()
    }

    //删除WidgetModel
    fun cleanupWidgetModels(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val widgetManager = GlanceAppWidgetManager(context)
            val widgetIds = widgetManager.getGlanceIds(WeatherAppWidget::class.java).map { glanceId ->
                widgetManager.getAppWidgetId(glanceId)
            }.toList()

            widgetModelDao.deleteNotIn(widgetIds)
        }
    }

    //更新WidgetModel数据
    suspend fun updateWidgetModelDataForFavoriteCity(
        favoriteId: Int,
        conditionLabel: String,
        currentTemperature: Float?,
        conditionIconRes: Int
    ) {
        widgetModelDao.getWidgetModelsByFavoriteId(favoriteId).forEach { model ->
            widgetModelDao.update(
                model.copy(
                    conditionLabel = conditionLabel,
                    currentTemperature = currentTemperature,
                    conditionIconRes = conditionIconRes
                )
            )
        }
        WeatherAppWidget().updateAll(appContext)
    }

    //创建Repository单例
    companion object {
        @Volatile
        private var Instance: WidgetModelRepository? = null

        fun get(context: Context): WidgetModelRepository {
            val appContext = context.applicationContext
            //双重判空
            return Instance ?: synchronized(this) {
                Instance ?: FavoriteDatabase.getDatabase(appContext).let { database ->//持有数据库单例
                    WidgetModelRepository(//构造Repository
                        appContext = appContext,
                        widgetModelDao = database.widgetModelDao()
                    ).also { Instance = it }
                }
            }
        }
    }
}
