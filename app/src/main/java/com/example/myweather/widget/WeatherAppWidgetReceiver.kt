package com.example.myweather.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.example.myweather.widget.model.WidgetModelRepository

class WeatherAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherAppWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val repository = WidgetModelRepository.get(context)
        repository.cleanupWidgetModels(context)
    }
    /**
     * 注意：替换 GlanceAppWidgetReceiver 的子类中的方法时，
     * 您必须调用超类 super.onDeleted(context, appWidgetIds) 实现，
     * 而非超类实现所调用的 AppWidgetProvider.goAsync。
     * 这意味着您的处理时间必须非常短。
     */
}
