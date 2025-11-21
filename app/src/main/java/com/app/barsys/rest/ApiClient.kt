package com.app.barsys.rest

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
//    private static final String BASE_URL = "http://100.25.0.153/public/api/"; Old Not to use
//    private static final String BASE_URL = "http://34.74.248.75/api/"; Old Not to Use
//    private const val BASE_URL = "http://dev.weisetechdev.com/barsys/public/api/"
//    private const val BASE_URL = "https://ci.api.barsys.com/api/"
//    private const val BASE_URL = "https://api.barsys.ai/api/"
//    private const val BASE_URL = "https://api.barsys.com/api/"
//    private const val Base_Url_parent_child_logic = "https://ci-api-ng-lsp40py.uc.gateway.dev/api/" with TOKEN --> val token = "e3bd69e0da2d0eda9c9b03aaeaf3155a"
//    private const val Base_Url_parent_child_logic = "https://api-ng-lsp40py.uc.gateway.dev/api/" with TOKEN --> val token = "54c5b51b07b0790e2dc90702658b1e4d"

    //production
   // private const val BASE_URL = "https://api-ng.barsys.com/api/"

    //development
    private const val BASE_URL = "https://ci.api-ng.barsys.com/api/"

    private const val BASE_URL_MEDYO = "https://barsys-01-lsp40py.uc.gateway.dev/api/"
    private const val BASE_URL_ZIP_CODE = "https://ziptasticapi.com/"

    //    private var retrofitBuParentIngredients: Retrofit? = null
    private var retrofit: Retrofit? = null
    private var retrofitMedyo: Retrofit? = null
    private var retrofitZipCode: Retrofit? = null

    val client: Retrofit?
        get() {
            if (retrofit == null) {

                val logging = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY   // Log full request/response
                }

                val httpClient = OkHttpClient.Builder()
                    .addInterceptor(logging)  // 👈 Add inspector
                    .readTimeout(60, TimeUnit.SECONDS)
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .build()

                retrofit = Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            return retrofit
        }

    val clientMedyo: Retrofit?
        get() {
            if (retrofitMedyo == null) {
                val httpClient: OkHttpClient = OkHttpClient.Builder()
                    .readTimeout(60, TimeUnit.SECONDS).connectTimeout(60, TimeUnit.SECONDS).build()
                retrofitMedyo = Retrofit.Builder()
                    .baseUrl(BASE_URL_MEDYO)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            return retrofitMedyo
        }

    val clientZipCode: Retrofit?
        get() {
            if (retrofitZipCode == null) {
                val httpClient: OkHttpClient =
                    OkHttpClient.Builder().readTimeout(60, TimeUnit.SECONDS)
                        .connectTimeout(60, TimeUnit.SECONDS).build()
                retrofitZipCode = Retrofit.Builder().baseUrl(BASE_URL_ZIP_CODE).client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create()).build()
            }
            return retrofitZipCode
        }

    /* val clientBuParentIngredients: Retrofit?
         get() {
             if (retrofitBuParentIngredients == null) {
                 val httpClient: OkHttpClient = OkHttpClient.Builder()
                     .readTimeout(60, TimeUnit.SECONDS).connectTimeout(60, TimeUnit.SECONDS).build()
                 retrofitBuParentIngredients = Retrofit.Builder()
                     .baseUrl(Base_Url_parent_child_logic)
                     .client(httpClient)
                     .addConverterFactory(GsonConverterFactory.create())
                     .build()
             }
             return retrofitBuParentIngredients
         }*/
}