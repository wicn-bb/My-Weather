package com.example.myweather.data.model

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.example.myweather.datastore.WeatherPreferences
import com.google.protobuf.InvalidProtocolBufferException
import java.io.InputStream
import java.io.OutputStream

object WeatherPreferencesSerializer : Serializer<WeatherPreferences> {
    override suspend fun readFrom(input: InputStream): WeatherPreferences {
        try {
            return WeatherPreferences.parseFrom(input)
        } catch (e: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot read proto.", e)
        }
    }

    override suspend fun writeTo(t: WeatherPreferences, output: OutputStream) = t.writeTo(output)

    override val defaultValue: WeatherPreferences = WeatherPreferences.getDefaultInstance()
}