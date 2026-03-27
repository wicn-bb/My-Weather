package com.example.myweather.data.network

import com.example.myweather.data.model.DailyResponse
import com.example.myweather.data.model.HourlyResponse
//import com.example.myweather.data.model.LocationResponse
import com.example.myweather.data.model.RealtimeResponse
import com.example.myweather.data.model.SearchDetailLocationResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("/v7/weather/now")
    suspend fun getRealtimeWeather(@Query("location") location: String): RealtimeResponse

    @GET("/v7/weather/10d")
    suspend fun getDailyWeather(@Query("location") location: String): DailyResponse

    @GET("/v7/weather/24h")
    suspend fun getHourlyWeather(@Query("location") location: String): HourlyResponse

    @GET("/geo/v2/city/lookup")
    suspend fun getLocationDetail(@Query("location") location: String): SearchDetailLocationResponse
}