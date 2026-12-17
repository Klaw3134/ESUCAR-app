package com.example.esucarapp.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory

object RetrofitClient {

    private const val SUPABASE_URL = "https://fbwzctqfcsncxnayvyxo.supabase.co/"
    const val SUPABASE_KEY = "sb_publishable_CMPXG3W0Atg3PNlV7CGpMA_zTyXY6gO"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val peticion = chain.request().newBuilder()
                .addHeader("apikey", SUPABASE_KEY)
                .build()
            chain.proceed(peticion)
        }
        .addInterceptor(loggingInterceptor)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(SUPABASE_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create()) // Procesa textos planos
            .addConverterFactory(GsonConverterFactory.create())    // Procesa JSONs
            .build()
            .create(ApiService::class.java)
    }
}
