package com.app.barsys.interfaces

import com.app.barsys.models.UserModel
import com.google.gson.JsonElement
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Url

interface BarsysInterfaces {


    @POST
    fun serviceCall(@Url url: String?): Call<JsonElement>

    @POST
    fun serviceCall(@Url url: String?, @Body userModel: UserModel?): Call<JsonElement>

    @POST
    fun serviceCall(
        @Url url: String,
        @Body objects: Any,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @GET
    fun allGetServiceCall(
        @Url url: String,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>
    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body objects: Any,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>
    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @PUT
    fun allPutServiceCall(
        @Url url: String,
        @Body objects: Any,
        @Header("Accesstoken") header: String?
    ): Call<JsonElement>

    @DELETE
    fun deleteServiceCall(
        @Url url: String,
        @Header("Accesstoken") header: String?
    ): Call<JsonElement>

    @Multipart
    @POST("user/upload/s3/images")
    fun addMedia(@Part file: MultipartBody.Part?, @Header("Accesstoken") header: String?): Call<JsonElement>
}