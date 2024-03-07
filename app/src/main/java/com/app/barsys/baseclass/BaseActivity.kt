package com.app.barsys.baseclass

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.LoginActivity
import com.app.barsys.interfaces.BarsysInterfaces
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.SessionModel
import com.app.barsys.rest.ApiClient
import com.app.barsys.utils.AppPreferences
import com.app.barsys.utils.Commons.Companion.showMessage
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.getPrefString
import com.app.barsys.utils.Config.setPrefInt
import com.app.barsys.utils.Constants.AddMultipleUserInventoryBaseGetApiCall
import com.app.barsys.utils.Constants.AddMultipleUserInventoryMixerGetApiCall
import com.app.barsys.utils.Constants.DeleteUserRecipe
import com.app.barsys.utils.Constants.DonotShowProgress
import com.app.barsys.utils.Constants.Followuser
import com.app.barsys.utils.Constants.GarnishApiCall
import com.app.barsys.utils.Constants.GetBrandCategory
import com.app.barsys.utils.Constants.GetBrandVideo
import com.app.barsys.utils.Constants.GetCocktailOfTheMonth
import com.app.barsys.utils.Constants.GetExploreVideos
import com.app.barsys.utils.Constants.GetFollowersRecipe
import com.app.barsys.utils.Constants.GetFollowing
import com.app.barsys.utils.Constants.GetUserBases
import com.app.barsys.utils.Constants.GetUserBrands
import com.app.barsys.utils.Constants.GetUserFavoritesApiCall
import com.app.barsys.utils.Constants.GetUserMixers
import com.app.barsys.utils.Constants.GetUserPlaylist
import com.app.barsys.utils.Constants.GetUserPlaylistMapping
import com.app.barsys.utils.Constants.GlassApiCall
import com.app.barsys.utils.Constants.IceApiCall
import com.app.barsys.utils.Constants.IngredientMixerApiCall
import com.app.barsys.utils.Constants.IngredientViewList
import com.app.barsys.utils.Constants.IngredientsApiCall
import com.app.barsys.utils.Constants.IngredientsBrandCall
import com.app.barsys.utils.Constants.InterCuratedBase
import com.app.barsys.utils.Constants.InterCuratedMixer
import com.app.barsys.utils.Constants.IsTermAccepted
import com.app.barsys.utils.Constants.LikePostApiCall
import com.app.barsys.utils.Constants.PlayListApiCall
import com.app.barsys.utils.Constants.PlayListApiCall1
import com.app.barsys.utils.Constants.PlayListApiCall2
import com.app.barsys.utils.Constants.PlayListApiCall3
import com.app.barsys.utils.Constants.PlayListApiCall4
import com.app.barsys.utils.Constants.PopularDrinks
import com.app.barsys.utils.Constants.PostCountApiCall
import com.app.barsys.utils.Constants.PostShareApiCall
import com.app.barsys.utils.Constants.PostUserFavoritesApiCall
import com.app.barsys.utils.Constants.PostViewList
import com.app.barsys.utils.Constants.RecipeApiCall
import com.app.barsys.utils.Constants.SearchMappingApiCall
import com.app.barsys.utils.Constants.Session
import com.app.barsys.utils.Constants.StatSearchEvent
import com.app.barsys.utils.Constants.StatUserEventLike
import com.app.barsys.utils.Constants.StatUserEventMake
import com.app.barsys.utils.Constants.StatUserEventView
import com.app.barsys.utils.Constants.Unfollowuser
import com.app.barsys.utils.Constants.UpdateStatUserEventMake
import com.app.barsys.utils.Constants.UserInventoryBaseGetApiCall
import com.app.barsys.utils.Constants.UserInventoryBaseGetApiCallL
import com.app.barsys.utils.Constants.UserInventoryMixerGetApiCall
import com.app.barsys.utils.Constants.UserInventoryMixerGetApiCallL
import com.app.barsys.utils.Constants.UserMixlogists
import com.app.barsys.utils.Constants.UserPopularDrinks
import com.app.barsys.utils.Constants.UserRecipeGetApiCall
import com.app.barsys.utils.Constants.UserRecommendations
import com.app.barsys.utils.Constants.VersionApiCall
import com.app.barsys.utils.Constants.ViewListForRecipe
import com.app.barsys.utils.Constants.authToken
import com.app.barsys.utils.Constants.introScreens
import com.app.barsys.utils.Constants.noInternet
import com.app.barsys.utils.Constants.userSessionId
import com.app.barsys.utils.MyProgressDialog
import com.google.gson.JsonElement
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

open class BaseActivity : AppCompatActivity() {
    val MULTIPART_FORM_DATA = "multipart/form-data"
    lateinit var activity: Activity
    private val filter = IntentFilter()
    val SEND_DATA = "android-er.sendatat"
    val READ_DATA = "android-er.readatat"
    val ACTION_GATT_CONNECTED = "android-er.ACTION_GATT_CONNECTED"
    val ACTION_GATT_DISCONNECTED = "android-er.ACTION_GATT_DISCONNECTED"
    val ACTION_DEVICE_NOT_FOUND = "android-er.ACTION_DEVICE_NOT_FOUNT"
    val ACTION_DEVICE_FOUND = "android-er.ACTION_DEVICE_FOUNT"
    val ACTION_MACHINE_RESET = "firmwaremachinereset"
    val RECONNECT_FOR_UPDATE = "android-er.reconnetforupdate"
    private val isRegistered = false
    var isCountRecipeApiCall = true
    var isCountIngredientApiCall = true
    var isCountPostApiCall = true
    lateinit var bluetoothButton: ImageView


    private var myProgressDialog: MyProgressDialog? = null
    private lateinit var context: Context
    fun getExploreVideos(context: Context, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> = apiService.allGetServiceCall("web/getvideoslink", accessToken)
        callService(call, tag!!, context!!)
    }

    fun getBlogs(context: Context, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces =
            ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "news",
            accessToken!!
        )
        callService(call, tag!!, context)
    }

    open fun getRecipeApicall(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces =
            ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "recipe",
            accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getAllplaylist(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces =
            ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "allplaylistwithrecipeid",
            accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getMixologists(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces =
            ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "user/mixologist",
            accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun brandApicall(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces =
            ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "brand",
            accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    private fun callService(call: Call<JsonElement>, tag: String, context: Context) {
        if (!isNetworkConnected(context)) {
            if (context is Activity && !context.isDestroyed) {
                showMessage(context, noInternet)
                return
            }
        }

        val strings = homePageTags()

        if (myProgressDialog == null || !myProgressDialog!!.isShowing) {
            if (strings != null) {
                if (context is Activity && !context.isDestroyed && tag != PostUserFavoritesApiCall && tag != PostShareApiCall && tag != LikePostApiCall && tag != PostCountApiCall && !strings.contains(
                        tag
                    ) && !tag.startsWith(PlayListApiCall)
                ) {
                    if (tag.startsWith("magentoUser") || context !is HomeActivity) {
                        myProgressDialog = MyProgressDialog.show(context, "", "")
                    }
                }
            }
        }

        this.context = context
        call!!.enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                if (context !is Activity || !context.isDestroyed) {
                    Log.d("Progreesss", "REACHED TAG $tag")

                    if (strings != null) {
                        if (tag != PostUserFavoritesApiCall && tag != PostShareApiCall && tag != LikePostApiCall && tag != PostCountApiCall && !strings.contains(
                                tag
                            ) && !tag.startsWith(PlayListApiCall) && (!(context is HomeActivity) || tag.startsWith(
                                "magentoUser"
                            ))
                        ) {
                            dismissProgressBar(context)
                        }
                    }

                    when (tag) {
                        Session -> {
                            val sessionModel = SessionModel.getSession(response.body()!!)
                            setPrefInt(userSessionId, sessionModel.id)
                            return
                        }

                        "feedback", "pushNotification", "blogsReadModel" -> return
                    }

                    if (response.isSuccessful) {/*when (tag) {
                            ViewListForRecipe -> {
                                isCountRecipeApiCall = true
                                val recipeCountModels = getRecipeList(response.body())
                                // Delete only data which is uploaded.
                                if (recipeCountModels != null && recipeCountModels.isNotEmpty()) {
                                    for (i in recipeCountModels.indices) {
                                        AppDatabase.getDatabase(context).recipeCountDao()
                                            .deleteForId(recipeCountModels[i].fkRecipeDisp)
                                    }
                                }
                            }

                            IngredientViewList -> {
                                isCountIngredientApiCall = true
                                val ingredientCountModelList = getIngredientList(response.body())
                                // Delete only data which is uploaded.
                                if (ingredientCountModelList != null && ingredientCountModelList.isNotEmpty()) {
                                    for (i in ingredientCountModelList.indices) {
                                        when {
                                            ingredientCountModelList[i].fkIngredientBase != 0 -> {
                                                val ingredientCountModel =
                                                    AppDatabase.getDatabase(context)
                                                        .ingredientCountDao()
                                                        .getBase(ingredientCountModelList[i].fkIngredientBase)
                                                if (ingredientCountModel != null) {
                                                    AppDatabase.getDatabase(context)
                                                        .ingredientCountDao()
                                                        .delete(ingredientCountModel)
                                                }
                                            }

                                            ingredientCountModelList[i].fkIngredientGarnish != 0 -> {
                                                val ingredientCountModel =
                                                    AppDatabase.getDatabase(context)
                                                        .ingredientCountDao()
                                                        .getGarnish(ingredientCountModelList[i].fkIngredientGarnish)
                                                if (ingredientCountModel != null) {
                                                    AppDatabase.getDatabase(context)
                                                        .ingredientCountDao()
                                                        .delete(ingredientCountModel)
                                                }
                                            }

                                            ingredientCountModelList[i].fkIngredientMixer != 0 -> {
                                                val ingredientCountModel =
                                                    AppDatabase.getDatabase(context)
                                                        .ingredientCountDao()
                                                        .getMixer(ingredientCountModelList[i].fkIngredientMixer)
                                                if (ingredientCountModel != null) {
                                                    AppDatabase.getDatabase(context)
                                                        .ingredientCountDao()
                                                        .delete(ingredientCountModel)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            PostViewList -> {
                                isCountPostApiCall = true
                                val postCountModelList = getPostCountList(response.body())
                                // Delete only data which is uploaded.
                                if (postCountModelList != null && postCountModelList.isNotEmpty()) {
                                    for (i in postCountModelList.indices) {
                                        val postCountModel =
                                            AppDatabase.getDatabase(context).postCountDao()
                                                .getPost(
                                                    postCountModelList[i].fk_post_id,
                                                    postCountModelList[i].post_type.toInt()
                                                )
                                        if (postCountModel != null) {
                                            AppDatabase.getDatabase(context).postCountDao()
                                                .delete(postCountModel)
                                        }
                                    }
                                }
                            }
                        }*/

                        val responseInterface = context as? ResponseInterface
                        responseInterface?.success(response.body(), tag)
                    } else {
                        if (context is HomeActivity) {
                            when {/* tag == GetUserFavoritesApiCall ||
                                         tag == InterCuratedBase ||
                                         tag == InterCuratedMixer ||
                                         tag == UserRecipeGetApiCall ||
                                         tag == UserInventoryBaseGetApiCallL ||
                                         tag == UserInventoryMixerGetApiCallL -> (context as HomeActivity).incrementApiCallLibrary()*/

                                /*  tag == UserInventoryBaseGetApiCall ||
                                          tag == UserInventoryMixerGetApiCall ||
                                          tag == GetUserBases ||
                                          tag == GetUserMixers ||
                                          tag == GetUserBrands -> (context as HomeActivity).incrementApiCallMyBar()*/

                                /* tag == UserPopularDrinks -> (context as HomeActivity).incrementApiCallHomeDrinks()
                                 else -> (context as HomeActivity).incrementApiCall()*/
                            }
                        }

                        val responseBody = response.errorBody()
                        try {
                            if (responseBody != null) {
                                val jObjError = JSONObject(responseBody.string())

                                if (tag != "loginApiCall") {
                                    when {
                                        jObjError.has("error") && jObjError.getString("error") == "Accesstoken Invalid" -> logout()
                                        jObjError.has("msg") -> showMessage(
                                            context, jObjError.getString("msg")
                                        )

                                        jObjError.has("message") -> showMessage(
                                            context, jObjError.getString("message")
                                        )
                                    }
                                } else {
                                    when (context) {/*is LoginActivity -> (context as LoginActivity).setInvalid()
                                        is ChangePasswordNew -> (context as ChangePasswordNew).setInvalid()*/
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                //showToast(apiFailed)
                Log.d("Progreesss", "REACHED FAILED TAG $tag")
                if (context !is HomeActivity) {
                    dismissProgressBar(context)
                }

                if (context is HomeActivity) {
                    when {/* tag == GetUserFavoritesApiCall ||
                                 tag == InterCuratedBase ||
                                 tag == InterCuratedMixer ||
                                 tag == UserRecipeGetApiCall ||
                                 tag == UserInventoryBaseGetApiCallL ||
                                 tag == UserInventoryMixerGetApiCallL -> (context as HomeActivity).incrementApiCallLibrary()

                         tag == UserInventoryBaseGetApiCall ||
                                 tag == UserInventoryMixerGetApiCall ||
                                 tag == GetUserBases ||
                                 tag == GetUserMixers ||
                                 tag == GetUserBrands -> (context as HomeActivity).incrementApiCallMyBar()

                         tag == UserPopularDrinks -> (context as HomeActivity).incrementApiCallHomeDrinks()
                         else -> {
                             if (tag == "firstRecipeApiCall") {
                                 (context as HomeActivity).callAPI()
                             } else {
                                 (context as HomeActivity).incrementApiCall()
                             }
                         }*/
                    }
                }
            }
        })
    }

    fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        return if (cm != null) {
            cm.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
        } else false
    }

    private fun homePageTags(): ArrayList<String>? {
        val strings = ArrayList<String>()
        strings.add(IngredientsApiCall)
        strings.add(IngredientsBrandCall)
        strings.add(SearchMappingApiCall)
        strings.add(GarnishApiCall)
        strings.add(GlassApiCall)
        strings.add(IceApiCall)
        strings.add(RecipeApiCall)
        strings.add(PopularDrinks)
        strings.add(PlayListApiCall)
        strings.add(PlayListApiCall1)
        strings.add(PlayListApiCall2)
        strings.add(PlayListApiCall3)
        strings.add(PlayListApiCall4)
        strings.add(GetBrandVideo)
        strings.add(UserRecommendations)
        strings.add(IngredientMixerApiCall)
        strings.add(UserMixlogists)
        strings.add(GetUserFavoritesApiCall)
        strings.add(UserInventoryBaseGetApiCall)
        strings.add(UserInventoryBaseGetApiCallL)
        strings.add(UserInventoryMixerGetApiCallL)
        strings.add(UserInventoryMixerGetApiCall)
        strings.add(Session)
        strings.add(IsTermAccepted)
        strings.add(StatUserEventLike)
        strings.add(InterCuratedMixer)
        strings.add(InterCuratedBase)
        strings.add(GetUserPlaylist)
        strings.add(GetUserPlaylistMapping)
        strings.add(GetUserBases)
        strings.add(GetUserMixers)
        strings.add(GetUserBrands)
        strings.add(UserRecipeGetApiCall)
        strings.add(DeleteUserRecipe)
        strings.add(VersionApiCall)
        strings.add(UserPopularDrinks)
        strings.add(GetBrandCategory)
        strings.add(UpdateStatUserEventMake)
        strings.add(StatUserEventLike)
        strings.add(StatUserEventView)
        strings.add(StatUserEventMake)
        strings.add(StatSearchEvent)
        strings.add(GetFollowersRecipe)
        strings.add(GetFollowing)
        strings.add(Followuser)
        strings.add(Unfollowuser)
        strings.add(DonotShowProgress)
        strings.add("accessTokenUpdate")
        strings.add("searchProducts")
        strings.add("getcartId")
        strings.add("getCartItems")
        strings.add("updateviewofnews")
        strings.add("getTictokvideos")
        strings.add(GetExploreVideos)
        strings.add(GetCocktailOfTheMonth)
        strings.add(ViewListForRecipe)
        strings.add(IngredientViewList)
        strings.add(PostViewList)
        strings.add("feedback")
        strings.add("getPopularCocktails")
        strings.add("pushNotification")
        strings.add("blogsReadModel")
        strings.add("deletecoasterIngredientModel")
        strings.add("coasterIngredients")
        strings.add("addCoasterIngredients")
        strings.add("addcoasterIngredientModel")
        strings.add(AddMultipleUserInventoryBaseGetApiCall)
        strings.add(AddMultipleUserInventoryMixerGetApiCall)
        return strings
    }

    fun dismissProgressBar(context: Context?) {
        try {
            if (context != null && !(context as Activity).isDestroyed && !context.isFinishing && myProgressDialog != null && myProgressDialog!!.isShowing) {
                myProgressDialog!!.dismiss()
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    private fun logout() {
        AppPreferences.instance.editor!!.clear().apply()
        Config.setPrefBoolean(introScreens, true)
        // AppDatabase.getDatabase(this).clearAllTables()
        val intent = Intent(this, LoginActivity::class.java)
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        dismissProgressBar(context)
    }
}