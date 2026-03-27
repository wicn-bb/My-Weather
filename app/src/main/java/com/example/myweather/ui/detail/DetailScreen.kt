package com.example.myweather.ui.detail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myweather.R
import com.example.myweather.WeatherTopAppBar
import com.example.myweather.ui.theme.MyWeatherTheme

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DetailScreen(
    canNavigateBack: Boolean = true,
    navigateBack: () -> Unit,
    idAndDailyIndex: PassingArgs,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = DetailViewModel.Factory)
) {
    LaunchedEffect(idAndDailyIndex) {//不阻塞ui线程
        viewModel.setIdAndDailyIndexData(idAndDailyIndex)
    }
    val uiState by viewModel.uiState.collectAsState()
    val detailScreenState = uiState.detailScreenState
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            WeatherTopAppBar(
                title = detailScreenState?.locationLabel ?: "",
                scrollBehavior = scrollBehavior,
                modifier = Modifier.fillMaxWidth(),
                onClick = navigateBack,
                canNavigateBack = canNavigateBack
            )
        }
    ) { innerPadding ->
        DetailScreenContent(
            screenState = detailScreenState ?: DetailScreenState(),
            contentPadding = innerPadding
        )
    }
}

@Composable
private fun DetailScreenContent(
    screenState: DetailScreenState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val cards = listOf(
        DetailMetricCard(
            title = "最高气温",
            value = formatTemperature(screenState.highTemperature),
            description = screenState.conditionLabel.ifBlank { "白天天气稳定" }
        ),
        DetailMetricCard(
            title = "最低气温",
            value = formatTemperature(screenState.lowTemperature),
            description = "昼夜温差 ${temperatureGap(screenState.highTemperature, screenState.lowTemperature)}\u00B0"
        ),
        DetailMetricCard(
            title = "湿度",
            value = "${screenState.humidity.toInt()}%",
            description = humidityDescription(screenState.humidity)
        ),
        DetailMetricCard(
            title = "紫外线",
            value = uvLabel(screenState.uvIndex),
            description = uvDescription(screenState.uvIndex)
        ),
        DetailMetricCard(
            title = "风向",
            value = screenState.windDirDay.ifBlank { "--" }
        ),
        DetailMetricCard(
            title = "风力",
            value = screenState.windScaleDay.ifBlank { "--" }.let {
                if (it == "--") it else "${it}级"
            }
        )
    )

    Box(modifier = modifier.fillMaxSize()) {
        DetailBackground(backgroundRes = screenState.backgroundRes)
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
            item { DetailHeroSection(screenState = screenState) }
            item { DetailMetricGrid(cards = cards) }
            item { SunriseSunsetCard(screenState = screenState) }
        }
    }
}

@Composable
private fun DetailBackground(
    backgroundRes: Int?,
    modifier: Modifier = Modifier
) {
    if(backgroundRes == null)return
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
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
private fun DetailHeroSection(
    screenState: DetailScreenState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = screenState.dayLabel,
                color = Color.Black.copy(alpha = 0.68f),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "${formatTemperature(screenState.highTemperature)} / ${formatTemperature(screenState.lowTemperature)}",
                color = Color.Black,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = screenState.conditionLabel,
                color = Color.Black.copy(alpha = 0.92f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "日出 ${screenState.sunrise}  ·  日落 ${screenState.sunset}",
                color = Color.Black.copy(alpha = 0.78f),
                style = MaterialTheme.typography.titleMedium
            )
        }
        if(screenState.iconDayRes != null)
            Image(
                painter = painterResource(screenState.iconDayRes),
                contentDescription = screenState.conditionLabel,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(104.dp)
            )
    }
}

@Composable
private fun DetailMetricGrid(
    cards: List<DetailMetricCard>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        cards.chunked(2).forEach { rowCards ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .height(IntrinsicSize.Min),//
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowCards.forEach { card ->
                    DetailMetricInfoCard(
                        card = card,
                        modifier = Modifier.weight(1f).fillMaxHeight()//实现2个card等高
                    )
                }
                if (rowCards.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DetailMetricInfoCard(
    card: DetailMetricCard,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
    ) {
        Text(
            text = card.title,
            color = Color.Black.copy(alpha = 0.72f),
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = card.value,
            color = Color.Black,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        if (card.description != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = card.description,
                color = Color.Black.copy(alpha = 0.74f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SunriseSunsetCard(
    screenState: DetailScreenState,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth()
    ) {
        SectionTitle(title = "日出日落")
        Spacer(modifier = Modifier.height(10.dp))
        Box(//形状+背景
            modifier = Modifier
                .fillMaxWidth()//宽度占满
                .height(2.dp)//高度2dp-细线
                .clip(RoundedCornerShape(999.dp))//两端裁剪成圆形
                .background(Color.Black.copy(alpha = 0.10f))//灰色底色
        ) {
            Box(//渐变填充
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(//填充渐变色
                            colors = listOf(
                                Color(0xFFE7B53D),
                                Color(0xFFF3D77A),
                                Color(0xFFE7B53D)
                            )
                        )
                    )
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (screenState.iconDayRes != null)
                SunriseSunsetPoint(
                    label = "日出",
                    time = screenState.sunrise,
                    iconRes = screenState.iconDayRes
                )
            if (screenState.iconNightRes != null)
                SunriseSunsetPoint(
                    label = "日落",
                    time = screenState.sunset,
                    iconRes = screenState.iconNightRes,
                    endAligned = true
                )
        }
    }
}

@Composable
private fun SunriseSunsetPoint(
    label: String,
    time: String,
    iconRes: Int,
    endAligned: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (endAligned) {
            Text(
                text = "$label $time",
                color = Color.Black,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                modifier = Modifier.size(28.dp)
            )
        } else {
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "$label $time",
                color = Color.Black,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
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
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            content()
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        modifier = modifier,
        color = Color.Black,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold
    )
}

private data class DetailMetricCard(
    val title: String,
    val value: String,
    val description: String? = null
)

private fun formatTemperature(value: Float): String = "${value.toInt()}\u00B0"

private fun temperatureGap(high: Float, low: Float): Int = (high - low).toInt()

private fun humidityDescription(humidity: Float): String = when {
    humidity < 30f -> "空气偏干"
    humidity < 70f -> "湿度较舒适"
    else -> "湿度偏高"
}

private fun uvLabel(uvIndex: Int): String = when {
    uvIndex <= 2 -> "${uvIndex}级·弱"
    uvIndex <= 4 -> "${uvIndex}级·较弱"
    uvIndex <= 6 -> "${uvIndex}级·中等"
    uvIndex <= 8 -> "${uvIndex}级·强"
    else -> "${uvIndex}级·很强"
}

private fun uvDescription(uvIndex: Int): String = when {
    uvIndex <= 2 -> "日晒影响较小"
    uvIndex <= 4 -> "外出可做基础防晒"
    uvIndex <= 6 -> "建议带遮阳伞或帽子"
    uvIndex <= 8 -> "中午外出要注意防晒"
    else -> "紫外线很强，尽量避免暴晒"
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DetailScreenPreview() {
    MyWeatherTheme {
        DetailScreenContent(
            screenState = sampleDetailScreenState(),
            contentPadding = PaddingValues(16.dp)
        )
    }
}
