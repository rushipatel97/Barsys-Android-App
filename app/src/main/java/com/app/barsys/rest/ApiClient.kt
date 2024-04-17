package com.app.barsys.rest


import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "http://dev.weisetechdev.com/barsys/public/api/"

    //private static final String BASE_URL = "http://100.25.0.153/public/api/"; Old Not to use
    //private static final String BASE_URL = "http://34.74.248.75/api/"; Old Not to Use
    //private static final String BASE_URL = "https://api.barsys.ai/api/";
    private var retrofit: Retrofit? = null
    val client: Retrofit?
        get() {
            if (retrofit == null) {
                val httpClient = OkHttpClient.Builder()
                retrofit = Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            return retrofit
        }
}
