package com.collection_app.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // ← Cambiar al backend propio de cobros_app cuando esté disponible.
    //   Actualmente comparte el mismo backend de login que delivered_app.
    private const val LOGIN_BASE_URL = "https://api-test.lmtnavitrans.com.co/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // TODO: cambiar a Level.NONE antes de publicar en producción
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val authApiService: AuthApiService by lazy {
        Retrofit.Builder()
            .baseUrl(LOGIN_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApiService::class.java)
    }
}
