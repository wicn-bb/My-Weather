package com.example.myweather.widget.ui

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.myweather.data.model.getSky
import com.example.myweather.widget.model.WidgetModel
import com.example.myweather.widget.model.WidgetState
import kotlin.math.roundToInt

@SuppressLint("RestrictedApi")
@Composable
fun FavoriteWeather(//TODO:页面内容待修改
    widgetScreenState: WidgetModel,
    onClick: Action,
    modifier: GlanceModifier = GlanceModifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorProvider(Color.Transparent))
            .cornerRadius(24.dp)
            .clickable(onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Image(
                provider = ImageProvider(widgetScreenState.conditionIconRes),
                contentDescription = widgetScreenState.conditionLabel,
                modifier = GlanceModifier.size(48.dp)
            )
            Spacer(modifier = GlanceModifier.width(12.dp))
            Text(
                text = "${widgetScreenState.currentTemperature.toTemperatureText()}",
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Medium
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Column {
                Text(
                    text = widgetScreenState.cityName,
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = widgetScreenState.conditionLabel,
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}


private fun Float?.toTemperatureText(): String {
    return if (this == null) "--" else "${roundToInt()}°"
}
