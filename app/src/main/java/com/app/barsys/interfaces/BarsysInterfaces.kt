package com.app.barsys.interfaces

import com.app.barsys.AIChatBotResponse
import com.app.barsys.ChatVisionRequest
import com.app.barsys.database.UserPlayListRecipes
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.eventmapping.AnalyticsRequest
import com.app.barsys.models.AddPreferenceQuestionsModel
import com.app.barsys.models.BarsysInstacartModelForMixlist
import com.app.barsys.models.BarsysInstacartModelForRecipe
import com.app.barsys.models.EventsResponseModel
import com.app.barsys.models.IngredientViewListModel
import com.app.barsys.models.OldDeviceNameModel
import com.app.barsys.models.PostCountListModel
import com.app.barsys.models.PostCountModel
import com.app.barsys.models.PostShareModel
import com.app.barsys.models.SearchModel
import com.app.barsys.models.SessionModel
import com.app.barsys.models.StationModel
import com.app.barsys.models.UserModel
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.models.ViewListModel
import com.google.gson.JsonElement
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Query
import retrofit2.http.Url
import retrofit2.Response

interface BarsysInterfaces {
    @POST
    fun deviceNameVerifyServiceCall(
        @Url url: String,
        @Query("device_name") deviceName: String,
        @Header("Accesstoken") header: String
    ): Call<OldDeviceNameModel>

    @FormUrlEncoded
    @POST
    fun addActivity(
        @Url url: String?,
        @Field("activity_type") activity_type: Int,
        @Field("deviceType") deviceType: Int,
        @Field("deviceId") deviceId: String,
        @Header("accessToken") header: String
    ): Call<JsonElement>

    @GET
    fun getBuParentIngredient(
        @Url url: String?,
        @Header("accessToken") header: String
    ): Call<JsonElement>

    @POST
    fun barsysInstacartRequestForMixList(
        @Url url: String?,
        @Body barsysInstacartModelForMixlist: BarsysInstacartModelForMixlist?
    ): Call<JsonElement>

    @POST
    fun barsysInstacartRequestForRecipe(
        @Url url: String?,
        @Body barsysInstacartModelForRecipe: BarsysInstacartModelForRecipe?
    ): Call<JsonElement>

    @GET
    fun zipCodeCheck(
        @Url url: String?
    ): Call<JsonElement>

    @POST
    fun checkMachineExistence(
        @Url url: String?,
        @Header("accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun shippingInformation(
        @Url url: String?,
        @Header("accesstoken") header: String
    ): Call<JsonElement>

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
    fun serviceCall(
        @Url url: String,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun serviceCall(
        @Url url: String,
        @Body userModel: UserModelUpdate,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun serviceCall(
        @Url url: String,
        @Body postCountModel: PostCountModel,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun serviceCall(
        @Url url: String,
        @Body postShareModel: PostShareModel,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun serviceCall(
        @Url url: String,
        @Body addPreferenceQuestionsModel: AddPreferenceQuestionsModel,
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
        @Body postCountListModel: PostCountListModel,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body viewListModel: ViewListModel,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body ingredientViewListModel: IngredientViewListModel,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body sessionModel: SessionModel,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body stationModel: StationModel,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body searchModel: SearchModel,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body userPlayListsTable: UserPlayListsTable,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body userPlayListRecipes: UserPlayListRecipes,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun allPostServiceCall(
        @Url url: String,
        @Body objects: Any,
    ): Call<JsonElement>

    @PUT
    fun allPutServiceCall(
        @Url url: String,
        @Body objects: Any,
        @Header("Accesstoken") header: String?
    ): Call<JsonElement>

    @PUT
    fun allPutServiceCall(
        @Url url: String,
        @Body stationModel: StationModel,
        @Header("Accesstoken") header: String?
    ): Call<JsonElement>

    @PUT
    fun allPutServiceCall(
        @Url url: String,
        @Body categoryPlayListsTable: UserPlayListsTable,
        @Header("Accesstoken") header: String?
    ): Call<JsonElement>

    @DELETE
    fun deleteServiceCall(
        @Url url: String,
        @Header("Accesstoken") header: String?
    ): Call<JsonElement>

    @DELETE
    fun allDeleteServiceCall(
        @Url url: String,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @Multipart
    @POST("user/upload/s3/images")
    fun addMedia(
        @Part file: MultipartBody.Part?,
        @Header("Accesstoken") header: String?
    ): Call<JsonElement>

    @Headers("Content-Type: application/json")
    @POST("api/chatvision")
    fun sendRequest(
        @Body request: ChatVisionRequest
    ): Call<AIChatBotResponse>

    @POST
    fun deviceVerifyServiceCall(
        @Url url: String,
        @Query("device_name") deviceName: String,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @POST
    fun deviceSaveServiceCall(
        @Url url: String,
        @Query("user_id") userID: String,
        @Query("old_device_name") oldDeviceName: String,
        @Query("new_device_name") newDeviceName: String,
        @Header("Accesstoken") header: String
    ): Call<JsonElement>

    @Headers("Content-Type: application/json")
    @POST("analytics")
    fun sendAnalyticsEvent(
        @Header("Authorization") token: String,
        @Body body: AnalyticsRequest
    ): Call<EventsResponseModel>
}