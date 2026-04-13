package com.example.myweather.widget.model

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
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
    private val widget = WeatherAppWidget()
    //新增WidgetModel
    //新增WidgetModel
    suspend fun createOrUpdate(model: WidgetModel) {
        widgetModelDao.upsert(model)
        val widgetManager = GlanceAppWidgetManager(appContext)
        widgetManager.getGlanceIds(WeatherAppWidget::class.java).map { glanceId ->
            val widgetId = widgetManager.getAppWidgetId(glanceId)
            if (widgetId == model.widgetId) {
                widget.update(appContext,glanceId)
            }
        }//只更新特定widgetId的widget
//        widget.updateAll(appContext)//更新所有 WeatherAppWidget 类型的实现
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
        val widgetIds: List<Int> = widgetModelDao.getWidgetModelsByFavoriteId(favoriteId).map { model ->
            widgetModelDao.update(
                model.copy(
                    conditionLabel = conditionLabel,
                    currentTemperature = currentTemperature,
                    conditionIconRes = conditionIconRes
                )
            )
            model.widgetId
        }
        val widgetManager = GlanceAppWidgetManager(appContext)
        widgetManager.getGlanceIds(WeatherAppWidget::class.java).map { glanceId ->
            val widgetId = widgetManager.getAppWidgetId(glanceId)
            if (widgetId in widgetIds) {
                widget.update(appContext,glanceId)
            }
        }//只更新特定widgetId的widget
//        widget.updateAll(appContext)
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