package com.app.barsys.rest

import com.app.barsys.interfaces.BarsysInterfaces
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClientAIChatBot {

    //production
    private const val BASE_URL_CI = "https://ci.agent-img.barsys.com/"
    private const val BASE_URL_PROD = "https://agent-img.barsys.com/"

    private val retrofit: Retrofit by lazy {
        val httpClient: OkHttpClient = OkHttpClient.Builder()
            .readTimeout(60, TimeUnit.SECONDS).connectTimeout(60, TimeUnit.SECONDS).build()
        Retrofit.Builder()
            .baseUrl(BASE_URL_CI)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val chatVisionService: BarsysInterfaces by lazy {
        retrofit.create(BarsysInterfaces::class.java)
    }
}