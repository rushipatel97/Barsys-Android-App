package com.app.barsys.rest

import com.app.barsys.interfaces.BarsysInterfaces
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClientEventMapping {

    //production
    private const val BASE_URL_CI = "https://defteros-service-staging-47447659942.us-central1.run.app/api/v1/"
    private const val BASE_URL_PROD = ""
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: BarsysInterfaces by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_CI)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(BarsysInterfaces::class.java)
    }
}