package com.example.myweather.data.model

import com.example.myweather.R

class Sky(
    val icon: Int,//图标
    val bg: Int//背景图片
)

private val sky = mapOf(
    "100" to Sky(R.drawable.ic_sunny_9, R.drawable.bg_sunny_1),
    "101" to Sky(R.drawable.ic_cloudy_1, R.drawable.bg_cool_4),
    "102" to Sky(R.drawable.ic_cloudy_1, R.drawable.bg_cool_4),
    "103" to Sky(R.drawable.ic_cloudy_1, R.drawable.bg_cool_4),
    "150" to Sky(R.drawable.ic_moon_10, R.drawable.bg_sunny_1),
    "151" to Sky(R.drawable.ic_night_9, R.drawable.bg_cool_4),
    "152" to Sky(R.drawable.ic_night_9, R.drawable.bg_cool_4),
    "153" to Sky(R.drawable.ic_night_9, R.drawable.bg_cool_4),
    "104" to Sky(R.drawable.ic_cloudy_1, R.drawable.bg_cool_4),
    "300" to Sky(R.drawable.ic_thunder_7, R.drawable.bg_heavy_rain_3),
    "301" to Sky(R.drawable.ic_thunder_7, R.drawable.bg_heavy_rain_3),
    "302" to Sky(R.drawable.ic_thunder_7, R.drawable.bg_heavy_rain_3),
    "303" to Sky(R.drawable.ic_thunder_7, R.drawable.bg_heavy_rain_3),
    "304" to Sky(R.drawable.ic_thunder_7, R.drawable.bg_heavy_rain_3),
    "305" to Sky(R.drawable.ic_light_rain_2, R.drawable.bg_rain_2),
    "306" to Sky(R.drawable.ic_moderate_rain_3, R.drawable.bg_rain_2),
    "307" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "308" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "309" to Sky(R.drawable.ic_light_rain_2, R.drawable.bg_rain_2),
    "310" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "311" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "312" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "313" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "314" to Sky(R.drawable.ic_moderate_rain_3, R.drawable.bg_rain_2),
    "315" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "316" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "317" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "318" to Sky(R.drawable.ic_heavy_rain_4, R.drawable.bg_heavy_rain_3),
    "350" to Sky(R.drawable.ic_thunder_7, R.drawable.bg_heavy_rain_3),
    "351" to Sky(R.drawable.ic_thunder_7, R.drawable.bg_heavy_rain_3),
    "399" to Sky(R.drawable.ic_light_rain_2, R.drawable.bg_rain_2),
    "405" to Sky(R.drawable.ic_sleet, R.drawable.bg_heavy_rain_3),//
    "406" to Sky(R.drawable.ic_sleet, R.drawable.bg_heavy_rain_3),//
    "407" to Sky(R.drawable.ic_light_snow_5, R.drawable.bg_heavy_rain_3),
    "408" to Sky(R.drawable.ic_light_snow_5, R.drawable.bg_heavy_rain_3),
    "409" to Sky(R.drawable.ic_heavy_snow_6, R.drawable.bg_heavy_rain_3),
    "410" to Sky(R.drawable.ic_heavy_snow_6, R.drawable.bg_heavy_rain_3),
    "456" to Sky(R.drawable.ic_heavy_snow_6, R.drawable.bg_heavy_rain_3),
    "457" to Sky(R.drawable.ic_heavy_snow_6, R.drawable.bg_heavy_rain_3),
    "499" to Sky(R.drawable.ic_heavy_snow_6, R.drawable.bg_heavy_rain_3),
    "404" to Sky(R.drawable.ic_sleet, R.drawable.bg_heavy_rain_3),//
    "400" to Sky(R.drawable.ic_light_snow_5, R.drawable.bg_heavy_rain_3),
    "401" to Sky(R.drawable.ic_light_snow_5, R.drawable.bg_heavy_rain_3),
    "402" to Sky(R.drawable.ic_heavy_snow_6, R.drawable.bg_heavy_rain_3),
    "403" to Sky(R.drawable.ic_heavy_snow_6, R.drawable.bg_heavy_rain_3),
    "1015" to Sky(R.drawable.ic_hail, R.drawable.bg_heavy_rain_3),//
    "502" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "511" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "512" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "513" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "514" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "515" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "500" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "501" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "509" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "510" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "503" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "507" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "508" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),
    "504" to Sky(R.drawable.ic_fog_8, R.drawable.bg_cool_4),

    "999" to Sky(R.drawable.ic_sunny_9,R.drawable.bg_sunny_1)
)

fun getSky(skycon: String) = sky[skycon] ?: sky["999"]!!