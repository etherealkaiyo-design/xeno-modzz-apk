package com.example.network

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.CertificatePinner
import okhttp3.ConnectionSpec
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkClient {

    @Volatile
    private var cachedService: ApiService? = null

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun isValidHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://", ignoreCase = true) && trimmed.length > 8
    }

    private fun normalizedHardcodedBaseUrl(): String {
        val raw = BuildConfig.BASE_URL.trim()
        require(isValidHttpsUrl(raw)) { "Hardcoded BuildConfig.BASE_URL must use HTTPS." }
        return if (raw.endsWith("/")) raw else "$raw/"
    }

    @Synchronized
    fun getService(
        deviceId: String,
        certSha256: String,
        assetDigest: String
    ): ApiService {
        val existing = cachedService
        if (existing != null) return existing

        val baseUrl = normalizedHardcodedBaseUrl()

        val headerInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Accept", "application/json")
                .addHeader("X-App-Version", BuildConfig.VERSION_NAME)
                .addHeader("X-Device-Id", deviceId)
                .addHeader("X-App-Cert", certSha256)
                .addHeader("X-Asset-Digest", assetDigest)
                .build()
            chain.proceed(request)
        }

        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
            .addInterceptor(headerInterceptor)

        val pinHost = BuildConfig.CERT_PIN_HOST.trim()
        val pinSha = BuildConfig.CERT_PIN_SHA256.trim()
        if (pinHost.isNotEmpty() && pinSha.startsWith("sha256/")) {
            clientBuilder.certificatePinner(
                CertificatePinner.Builder()
                    .add(pinHost, pinSha)
                    .build()
            )
        }

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            clientBuilder.addInterceptor(logging)
        }

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clientBuilder.build())
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        return retrofit.create(ApiService::class.java).also {
            cachedService = it
        }
    }
}
