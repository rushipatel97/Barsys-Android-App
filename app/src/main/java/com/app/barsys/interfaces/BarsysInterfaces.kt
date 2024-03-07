package com.app.barsys.interfaces

import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Url

interface BarsysInterfaces {
    @GET
    fun allGetServiceCall(
        @Url url: String,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>
}