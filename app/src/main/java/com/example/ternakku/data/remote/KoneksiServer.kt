package com.example.ternakku.data.remote


import android.app.Application
import com.example.ternakku.data.local.TokenManager
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.JaringanAuthRepository
import com.example.ternakku.data.repository.JaringanHewanRepository

interface ContainerApp {
    val tokenManager: TokenManager
    val apiService: ApiService
    val authRepository: AuthRepository
    val hewanRepository: HewanRepository
}

class DefaultContainerApp(override val tokenManager: TokenManager) : ContainerApp {
    private val baseurl = "http://10.0.2.2:3000/api/v1/"

    // Menambahkan header Authorization jika token tersedia
    private val authInterceptor = Interceptor { chain ->
        val token = runBlocking { tokenManager.ambilToken() }
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }

    // Mencatat request dan respons di Logcat
    val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val klien = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .addConverterFactory(
            Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            }.asConverterFactory("application/json".toMediaType())
        )
        .client(klien)
        .build()

    override val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        JaringanAuthRepository(apiService, tokenManager)
    }

    override val hewanRepository: HewanRepository by lazy {
        JaringanHewanRepository(apiService)
    }
}

class TernakKUApp : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(TokenManager(this))
    }
}