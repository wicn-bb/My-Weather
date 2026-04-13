package com.example.myweather.data

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.myweather.WeatherApplication.Companion.KEY_ID
import com.example.myweather.WeatherApplication.Companion.PRIVATE_KEY
import com.example.myweather.WeatherApplication.Companion.PROJECT_ID
import com.example.myweather.data.database.FavoriteDatabase
import com.example.myweather.data.network.WeatherApiService
import com.example.myweather.data.repository.PreferencesRepository
import com.example.myweather.data.repository.SearchRepository
import com.example.myweather.data.repository.WeatherRepository
import com.example.myweather.sync.workers.WeatherWorkerFactory
import com.example.myweather.weatherPreferencesDataStore
import com.example.myweather.widget.model.WidgetModelRepository
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Base64
import kotlinx.serialization.json.Json
import net.i2p.crypto.eddsa.EdDSAEngine
import net.i2p.crypto.eddsa.EdDSAPrivateKey
import net.i2p.crypto.eddsa.spec.EdDSANamedCurveTable
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

@RequiresApi(Build.VERSION_CODES.O)
class WeatherContainer(
    private val context: Context
) {
    private val baseUrl = "https://mc3v5aa9jq.re.qweatherapi.com"
    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer ${generateJwt()}")
                .build()
            chain.proceed(request)
        }
        .build()

    private val retrofit = Retrofit.Builder()
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .baseUrl(baseUrl)
        .build()

    private val retrofitService: WeatherApiService by lazy {
        retrofit.create(WeatherApiService::class.java)
    }

    private val database: FavoriteDatabase by lazy {
        FavoriteDatabase.getDatabase(context)
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepository(
            weatherApiService = retrofitService,
            weatherCacheDao = database.weatherCacheDao(),
            json = json
        )
    }

    val searchRepository: SearchRepository by lazy {
        SearchRepository(
            weatherApiService = retrofitService,
            favoriteDao = database.favoriteDao()
        )
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(
            weatherPreferencesDataStore = context.weatherPreferencesDataStore,
        )
    }

    val widgetModelRepository: WidgetModelRepository by lazy {//TODO：注入部分待修改
        WidgetModelRepository.get(context)
    }

    val weatherWorkerFactory by lazy {
        WeatherWorkerFactory(
            searchRepository = searchRepository,
            weatherRepository = weatherRepository,
            widgetModelRepository = widgetModelRepository
        )
    }

    //jwt加密用方法
    private fun generateJwt(): String {
        val iat = System.currentTimeMillis() / 1000L - 30L
        val exp = iat + 900L

        val headerJson = """{"alg":"EdDSA","kid":"$KEY_ID"}"""
        val payloadJson = """{"sub":"$PROJECT_ID","iat":$iat,"exp":$exp}"""

        val encoder = Base64.getUrlEncoder().withoutPadding()
        val headerEncoded = encoder.encodeToString(headerJson.toByteArray(StandardCharsets.UTF_8))
        val payloadEncoded = encoder.encodeToString(payloadJson.toByteArray(StandardCharsets.UTF_8))
        val signingInput = "$headerEncoded.$payloadEncoded"

        val privateKey = parsePrivateKey(PRIVATE_KEY)
        val spec = EdDSANamedCurveTable.getByName(EdDSANamedCurveTable.ED_25519)
        val signer = EdDSAEngine(MessageDigest.getInstance(spec.hashAlgorithm))
        signer.initSign(privateKey)
        signer.update(signingInput.toByteArray(StandardCharsets.UTF_8))
        val signatureEncoded = encoder.encodeToString(signer.sign())

        return "$signingInput.$signatureEncoded"
    }
    private fun parsePrivateKey(privateKeyPem: String): EdDSAPrivateKey {
        val normalizedPem = privateKeyPem
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        val privateKeyBytes = Base64.getDecoder().decode(normalizedPem)
        val encodedKeySpec = PKCS8EncodedKeySpec(privateKeyBytes)
        return EdDSAPrivateKey(encodedKeySpec)
    }
}
