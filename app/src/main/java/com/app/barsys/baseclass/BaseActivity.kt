package com.app.barsys.baseclass

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.Cursor
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.Settings
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.app.barsys.R
import com.app.barsys.activities.AllMixListActivity
import com.app.barsys.activities.BarsActivity
import com.app.barsys.activities.BarsAndMixologistsListActivity
import com.app.barsys.activities.BarsListActivity
import com.app.barsys.activities.BlogDetailsActivity
import com.app.barsys.activities.BlogListActivity
import com.app.barsys.activities.CrowdFavoritesListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.LoginActivity
import com.app.barsys.activities.MedyoOptionListActivity
import com.app.barsys.activities.MedyoRecipeActivity
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.activities.MixologistActivity
import com.app.barsys.activities.MyDrinksActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.PreferenceActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.activities.StationActivity
import com.app.barsys.activities.StationSelectionActivity
import com.app.barsys.activities.TermsConditionsScreen
import com.app.barsys.activities.WelcomeActivity
import com.app.barsys.activities.YourInfoActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.application.BarsysApplication.Companion.deepLinkStr
import com.app.barsys.application.BarsysApplication.Companion.hashMap
import com.app.barsys.application.BarsysApplication.Companion.isFromDeepLinks
import com.app.barsys.bluetooth.AvailableMachinesDialog
import com.app.barsys.bluetooth.BLservice
import com.app.barsys.bluetooth.Interchange
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.database.UserFavoritesModel
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.database.UserPlayListRecipes
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.interfaces.BarsysInterfaces
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.ActInfo
import com.app.barsys.models.AddPreferenceQuestionsModel
import com.app.barsys.models.BarsysInstacartModelForMixlist
import com.app.barsys.models.BarsysInstacartModelForRecipe
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.IngredientCountModel.CREATOR.getIngredientList
import com.app.barsys.models.IngredientViewListModel
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.OryUserModel
import com.app.barsys.models.PostCountListModel
import com.app.barsys.models.PostCountModel
import com.app.barsys.models.PostCountModel.CREATOR.getPostCountList
import com.app.barsys.models.PostRecipeModel
import com.app.barsys.models.PostShareModel
import com.app.barsys.models.RecipeCountModel.CREATOR.getRecipeList
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.SearchModel
import com.app.barsys.models.SessionModel
import com.app.barsys.models.ShippingInfoModel
import com.app.barsys.models.StatEvent
import com.app.barsys.models.StatEventIngredients
import com.app.barsys.models.StationModel
import com.app.barsys.models.UserModel
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.models.ViewListModel
import com.app.barsys.otamodule.data.OTAUploadCode
import com.app.barsys.rest.ApiClient
import com.app.barsys.services.BluetoothService
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.AppPreferences
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Commons.Companion.showMessage
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getJsonArray
import com.app.barsys.utils.Config.Companion.getJsonInt
import com.app.barsys.utils.Config.Companion.getJsonLong
import com.app.barsys.utils.Config.Companion.getJsonObject
import com.app.barsys.utils.Config.Companion.getJsonString
import com.app.barsys.utils.Config.Companion.getPrefBoolean
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Config.Companion.setPrefBoolean
import com.app.barsys.utils.Config.Companion.setPrefInt
import com.app.barsys.utils.Config.Companion.setPrefLong
import com.app.barsys.utils.Config.Companion.setPrefString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.AddMultipleUserInventoryBaseGetApiCall
import com.app.barsys.utils.Constants.AddMultipleUserInventoryMixerGetApiCall
import com.app.barsys.utils.Constants.BarsysWebAPP
import com.app.barsys.utils.Constants.DeleteStations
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
import com.app.barsys.utils.Constants.PostStations
import com.app.barsys.utils.Constants.PostUserFavoritesApiCall
import com.app.barsys.utils.Constants.PostViewList
import com.app.barsys.utils.Constants.PutStations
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
import com.app.barsys.utils.Constants.UserRecommendations
import com.app.barsys.utils.Constants.VersionApiCall
import com.app.barsys.utils.Constants.ViewListForRecipe
import com.app.barsys.utils.Constants.authToken
import com.app.barsys.utils.Constants.clientId
import com.app.barsys.utils.Constants.codeVerified
import com.app.barsys.utils.Constants.emailAddress
import com.app.barsys.utils.Constants.introScreens
import com.app.barsys.utils.Constants.phoneNumber
import com.app.barsys.utils.Constants.userDisplayImage
import com.app.barsys.utils.Constants.userDob
import com.app.barsys.utils.Constants.userEmail
import com.app.barsys.utils.Constants.userHardware
import com.app.barsys.utils.Constants.userId
import com.app.barsys.utils.Constants.userName
import com.app.barsys.utils.Constants.userSessionId
import com.app.barsys.utils.Constants.userType
import com.app.barsys.utils.Constants.usermagentoStoreUserId
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.LoginFlowDialogs.Companion.SMS_CODE_RETRIVE
import com.app.barsys.utils.MyProgressDialog
import com.app.barsys.utils.NetworkObserver
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.dynamiclinks.DynamicLink
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.urbanairship.UAirship
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.BufferedReader
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.system.exitProcess

open class BaseActivity : AppCompatActivity() {

    companion object {
        var activity: Activity? = null
        var isCountRecipeApiCall = true
        var isCountIngredientApiCall = true
        var isCountPostApiCall = true
        var connectedDeviceName = ""
    }

    private val BLUETOOTH_PERMISSIONS_S = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        arrayOf()
    }
    private val BLUETOOTH_PERMISSIONS_S1 = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
    } else {
        arrayOf()
    }

    private val BLUETOOTH_PERMISSIONS = arrayOf(
        Manifest.permission.BLUETOOTH,
        Manifest.permission.BLUETOOTH_ADMIN,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    private val filter = IntentFilter()
    private val SEND_DATA = "android-er.sendatat"
    private val READ_DATA: String = "android-er.readatat"
    private val ACTION_GATT_CONNECTED = "android-er.ACTION_GATT_CONNECTED"
    private val ACTION_GATT_DISCONNECTED = "android-er.ACTION_GATT_DISCONNECTED"
    private val ACTION_DEVICE_NOT_FOUND = "android-er.ACTION_DEVICE_NOT_FOUNT"
    private val ACTION_DEVICE_FOUND = "android-er.ACTION_DEVICE_FOUNT"
    private val ACTION_MACHINE_RESET = "firmwaremachinereset"
    private val RECONNECT_FOR_UPDATE = "android-er.reconnetforupdate"
    private lateinit var networkObserver: NetworkObserver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Global crash handler: logs and shows toast
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("GlobalCrashHandler", "Uncaught exception in thread ${thread.name}", throwable)
            runOnUiThread {
                Toast.makeText(
                    this,
                    "Unexpected error occurred. Restarting app...",
                    Toast.LENGTH_LONG
                ).show()
            }
            // Optional: restart or finish
            Process.killProcess(Process.myPid())
            exitProcess(2)
        }

        // Observe network
        networkObserver = NetworkObserver(this)
        networkObserver.observe(this) { connected ->
            if (!connected) {
                showNetworkLost()
            } else {
                showNetworkRestored()
            }
        }
    }

    protected open fun showNetworkLost() {
        println("Off-online")
    }

    protected open fun showNetworkRestored() {
        println("Back-online")
    }

    private fun checkPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(
                activity!!, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                activity!!, Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                activity!!, Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(
                activity!!, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun askPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(activity!!, BLUETOOTH_PERMISSIONS_S, 23)
        } else {
            ActivityCompat.requestPermissions(activity!!, BLUETOOTH_PERMISSIONS, 22)
        }
    }

    private var isRegistered = false

    private var myProgressDialog: MyProgressDialog? = null
    private lateinit var context: Context

    fun addActivity(context: Context?, actInfo: ActInfo, tag: String) {
        val at = getPrefString(authToken)
        val apiService: BarsysInterfaces? = ApiClient.client?.create(BarsysInterfaces::class.java)
        apiService?.let {
            val call: Call<JsonElement> = it.addActivity(
                "user/addActivity",
                actInfo.activity_type,
                actInfo.deviceType,
                actInfo.deviceId,
                at!!
            )
            callService(call, tag, context!!)
        }
    }

    open fun checkMachineExistence(context: Context?, machineCode: String?, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        Log.d("TAG", "checkMachineExistence: $machineCode")
        val apiService: BarsysInterfaces =
            ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.checkMachineExistence(
                "user/checkMachineExistence?machineId=$machineCode",
                accessToken
            )
        callService(call, tag!!, context!!)
    }

    open fun submitShippingInformation(
        context: Context?,
        shippingInfoModel: ShippingInfoModel?,
        tag: String?
    ) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces =
            ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.shippingInformation(
                "user/barsys360MixerOrderStoreRecords?" +
                        "machineId=${shippingInfoModel?.machineId}&" +
                        "name=${shippingInfoModel?.name}&" +
                        "address1=${shippingInfoModel?.address1}&" +
                        "address2=${shippingInfoModel?.address2}&" +
                        "city=${shippingInfoModel?.city}&" +
                        "state=${shippingInfoModel?.state}&" +
                        "country=${shippingInfoModel?.country}&" +
                        "zip_code=${shippingInfoModel?.zip_code}&" +
                        "phone=${shippingInfoModel?.phone}&" +
                        "email=${shippingInfoModel?.email}", accessToken
            )
        callService(call, tag!!, context!!)
    }

    open fun zipCodeCheckCall(context: Context?, zipCode: String, tag: String?) {
        val apiService: BarsysInterfaces =
            ApiClient.clientZipCode?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> = apiService.zipCodeCheck(zipCode)
        callService(call, tag!!, context!!)
    }

    open fun barsysInstacartRequest(
        context: Context?,
        barsysInstacartModelForMixlist: BarsysInstacartModelForMixlist?,
        barsysInstacartModelForRecipe: BarsysInstacartModelForRecipe?,
        tag: String?
    ) {
        val apiService: BarsysInterfaces =
            ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> = if (barsysInstacartModelForMixlist == null) {
            apiService.barsysInstacartRequestForRecipe(
                "barsysInstacartRequest",
                barsysInstacartModelForRecipe
            )
        } else {
            apiService.barsysInstacartRequestForMixList(
                "barsysInstacartRequest",
                barsysInstacartModelForMixlist
            )
        }
        callService(call, tag!!, context!!)
    }

    open fun getBuParentIngredients(context: Context?, tag: String?) {
        val token = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.getBuParentIngredient("parent_ingredients", token.toString())
        callService(call, tag!!, context!!)
    }

    open fun loginApiCall(
        context: Context?, email_address: String, password: String, tag: String?
    ) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/login?email_address=$email_address&password=$password")
        callService(call, tag!!, context!!)
    }

    open fun loginApiCallv1(
        context: Context?, phoneNumber: String, tag: String?
    ) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/loginv1?phone_number=$phoneNumber")
        callService(call, tag!!, context!!)
    }

    open fun signUpCallv1(
        context: Context?, userModel: UserModel, tag: String?
    ) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> = apiService.allPostServiceCall("user/signupv1", userModel)
        callService(call, tag!!, context!!)
    }

    open fun updateDeviceToken(context: Context?, tag: String?) {/* val uniqueID = UUID.randomUUID().toString()
         val accessToken = getPrefString(authToken)!!
         val uId = getPrefInt(userId)
         FirebaseMessaging.getInstance().getToken().addOnCompleteListener { task ->
             if (!task.isSuccessful()) {
                 return@addOnCompleteListener
             }
             val token: String = task.getResult()
             setPrefString(Constants.uniqueId, uniqueID)
             val pushModel = PushModel(uId, accessToken, uniqueID, "0", token)
             val apiService: BarsysInterfaces =
                 ApiClient.client?.create(BarsysInterfaces::class.java)!!
             val call: Call<JsonElement> =
                 apiService.allPostServiceCall("user/updatedevicetoken", pushModel, accessToken)
             callService(call, tag!!, context!!)
         }*/
    }

    open fun facebookCall(context: Context?, email: String, fbAccessToken: String, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/facebook/login?fbAccessToken=$fbAccessToken&email=$email")
        callService(call, tag!!, context!!)
    }

    open fun googleCall(
        context: Context?, emailAddress: String, userName: String, token: String, tag: String?
    ) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/gmail/login?gmAccessToken=$token&email=$emailAddress&username=$userName")
        callService(call, tag!!, context!!)
    }

    open fun googleCallV1(
        context: Context?, emailAddress: String, userName: String, token: String, tag: String?
    ) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/gmail/loginv1?gmAccessToken=$token&email=$emailAddress&username=$userName")
        callService(call, tag!!, context!!)
    }

    open fun signUpApiCall(context: Context?, userModel: UserModel, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> = apiService.serviceCall("user/signup", userModel)
        callService(call, tag!!, context!!)
    }

    fun orySignup(context: Context, oryUserModel: OryUserModel, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allPostServiceCall("oryRegistrationFlow", oryUserModel, accessToken)
        callService(call, tag!!, context)
    }

    fun oryLogin(context: Context, oryUserModel: OryUserModel, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allPostServiceCall("oryLoginFlow", oryUserModel, accessToken)
        callService(call, tag!!, context)
    }

    open fun getUserCustomRecipeApicall(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "user/recipe", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getPreferenceQuestions(context: Context?, filter: String?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getPreferenceQuestions?filter=" + filter, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun addPreferenceQuestions(
        context: Context?,
        addPreferenceQuestionsModel: AddPreferenceQuestionsModel,
        tag: String?
    ) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.serviceCall(
            "addPreferenceQuestionAnswer", addPreferenceQuestionsModel, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun verifyphonenumberv1(context: Context?, phoneNumber: String, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.serviceCall("user/verifyphonenumberv1?phone_number=$phoneNumber")
        callService(call, tag!!, context!!)
    }

    open fun updateuser(context: Context?, userModelUpdate: UserModelUpdate, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/updateuser", userModelUpdate, accessToken!!)
        callService(call, tag!!, context!!)
    }

    open fun verifyphonenumber(
        context: Context?,
        phoneNumber: String,
        tag: String?,
        authenticationToken: String
    ) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allPostServiceCall(
            "user/verifyphonenumber?phone_number=$phoneNumber", authenticationToken
        )
        callService(call, tag!!, context!!)
    }

    open fun verifyphonenumberOTP(
        context: Context?, phoneNumber: String, otp: String, tag: String?
    ) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call =
            apiService.serviceCall("user/verifyphonenumberotpv1?phone_number=$phoneNumber&otp=$otp")
        callService(call, tag!!, context!!)
    }

    open fun verifyAndUpdatePhoneNumberOTP(
        context: Context?, phoneNumber: String, otp: String, tag: String?
    ) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call =
            apiService.serviceCall(
                "user/verifyandupdatephonenumberotp?phone_number=$phoneNumber&otp=$otp",
                accessToken!!
            )
        callService(call, tag!!, context!!)
    }

    open fun forgotPasswordVerifyOtp(
        context: Context,
        isPhone: String,
        otp: String,
        fkUserId: Int,
        tag: String
    ) {
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call =
            apiService.serviceCall("user/forgotpasswordverifyotp?is_phone=$isPhone&otp=$otp&fk_user_id=$fkUserId")
        callService(call, tag, context)
    }

    open fun changePasswordByOtp(
        context: Context,
        fkUserId: Int,
        isPhone: String,
        token: String,
        newPassword: String,
        tag: String
    ) {
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call =
            apiService.serviceCall("user/changepasswordbyotp?fk_user_id=$fkUserId&new_password=$newPassword&token=$token&is_phone=$isPhone")
        callService(call, tag, context)
    }


    open fun addUserInventoryBase(
        context: Context?, userInventoryBaseModel: UserInventoryBaseModel, tag: String?
    ) {
        Log.d("TAG", "addUserInventoryBase: ${Gson().toJson(userInventoryBaseModel)}")
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allPostServiceCall(
            "user/v1/inventory/base", userInventoryBaseModel, accessToken!!
        )
        callService(call, tag!!, context!!)/*if (mBindedService != null && mBindedService!!.btConnect) {
            val userId = getPrefInt(Constants.userId)
            val coasterIngredientModel = CoasterIngredientModel(
                deviceFinal.getName(), userId, userInventoryBaseModel.fkIngredientBase,
                userInventoryBaseModel.originalQuanity, "0"
            )
            addIngredientToCoaster(this, coasterIngredientModel, "addcoasterIngredientModel")
        }*/
    }

    open fun updateStationQuantity(message: String) {
        try {
            val parsedData = Constants.parseMessage(message)
            parsedData.forEach { (stationName, quantity) ->

                AppDatabase.getDatabase(this)?.stationDao()!!.update(
                    stationName.toString(), quantity
                )
                Log.e("checkStationData", "Station Name: " + stationName)
                Log.e("checkStationData", "Quantities: " + quantity)
                val stationModel =
                    AppDatabase.getDatabase(this)!!.stationDao().getAll(stationName.toString())
                if (stationModel != null) {
                    updateStations(
                        this,
                        stationModel,
                        PutStations
                    )
                }
            }

        } catch (e: IllegalArgumentException) {
            println(e.message)
        }
    }


    open fun addUserInventoryMixer(
        context: Context?, userInventoryMixerModel: UserInventoryMixerModel, tag: String?
    ) {
        val accessToken = getPrefString(authToken)
        Log.d("TAG", "addUserInventoryBase: ${Gson().toJson(userInventoryMixerModel)}")
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allPostServiceCall(
            "user/v1/inventory/mixer", userInventoryMixerModel, accessToken!!
        )
        callService(call, tag!!, context!!)/*if (mBindedService != null && mBindedService!!.btConnect) {
            val userId = getPrefInt(Constants.userId)
            val coasterIngredientModel = CoasterIngredientModel(
                deviceFinal.getName(), userId, userInventoryMixerModel.fkIngredientMixer,
                userInventoryMixerModel.originalQuanity, "1"
            )
            addIngredientToCoaster(this, coasterIngredientModel, "addcoasterIngredientModel")
        }*/
    }

    open fun getUserInventoryMixer(context: Context?, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.allGetServiceCall("user/inventory/v1/mixer", accessToken)
        callService(call, tag!!, context!!)
    }

    open fun getUserPlaylist(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "user/playlist", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun deletePlaylist(context: Context?, playListId: Int, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.deleteServiceCall("user/playlist/$playListId", accessToken)
        callService(call, tag!!, context!!)
    }

    fun updateViewOfNews(context: Context, id: Int, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall("news/updateviewofnews?id=$id", accessToken!!)
        callService(call, tag, context)
    }

    fun getNewsdetails(context: Context, id: Int, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allGetServiceCall("news/newsdetails?id=$id", accessToken!!)
        callService(call, tag, context)
    }

    fun getCommonNewsDetails(context: Context, id: Int, tag: String) {
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allGetServiceCall("getCommonNewsDetails?id=$id", BarsysWebAPP)
        callService(call, tag, context)
    }

    fun deleteUserInventoryBase(context: Context, id: Int, baseId: Int, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.deleteServiceCall("user/inventory/base/$id", accessToken)
        callService(call, tag, context)

        /*if (mBindedService != null && mBindedService.btConnect) {
            deleteIngredientOfCoasterByDetails(this, baseId, "0", deviceFinal.name, "deletecoasterIngredientModel")
        }*/
    }

    fun deleteUserInventoryMixer(context: Context, id: Int, mixerId: Int, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.deleteServiceCall("user/inventory/mixer/$id", accessToken)
        callService(call, tag, context)

        /*if (mBindedService != null && mBindedService.btConnect) {
            deleteIngredientOfCoasterByDetails(this, mixerId, "1", deviceFinal.name, "deletecoasterIngredientModel")
        }*/
    }

    fun deleteUser(context: Context, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.deleteServiceCall("user/deleteuser", accessToken)
        callService(call, tag, context)
    }


    open fun likeUnlike(context: Context?, likeUnlikeModel: LikeUnlikeModel, tag: String?) {
        linkunlikCall(context, likeUnlikeModel, tag)

    }

    open fun statsEventApiCall(fkRecipeId: Int, fkCustomRecipeId: Int, whichEvent: Int) {
        val sessionId = getPrefInt(userSessionId)
        val calendar = Calendar.getInstance()
        val day = calendar[Calendar.DATE]
        val month = calendar[Calendar.MONTH] + 1
        val year = calendar[Calendar.YEAR]
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        var statEventIngredients: java.util.ArrayList<StatEventIngredients> = java.util.ArrayList()
        var publishedBy = 0
        var isLike = 0
        if (fkRecipeId != 0) {
            val recipeModel =
                AppDatabase.getDatabase(this)!!.recipeDao()!!.getFromId(fkRecipeId)
            recipeModel.curatedIngredientsBaseModels =
                AppDatabase.getDatabase(this)!!.curatedIngredientsBaseDao()!!
                    .getAll(fkRecipeId) as ArrayList<CuratedIngredientsBaseModel>
            recipeModel.curatedMixersBaseModels =
                AppDatabase.getDatabase(this)!!.curatedIngredientsMixerDao()!!
                    .getAll(fkRecipeId) as ArrayList<CuratedMixersBaseModel>
            recipeModel.curatedIngredientsGarnishModels =
                AppDatabase.getDatabase(this)!!.curatedIngredientsGarnishDao()!!
                    .getAll(fkRecipeId) as ArrayList<CuratedIngredientsGarnishModel>
            isLike = recipeModel.likedByYou
            statEventIngredients = getIngredients(recipeModel)
            publishedBy = AppDatabase.getDatabase(this)!!.recipeDao()!!.getPublishedBy(fkRecipeId)
        } else if (fkCustomRecipeId != 0 && whichEvent == 3) {
            val recipeModel = Constants.setCustomRecipeData(this, fkCustomRecipeId)
            if (recipeModel != null) {
                isLike = recipeModel.likedByYou
                statEventIngredients = getIngredients(recipeModel)
            }
        }
        if (whichEvent == 1) {
            val statEventLike = StatEvent(
                0,
                fkRecipeId,
                fkCustomRecipeId,
                0,
                publishedBy,
                sessionId,
                0,
                0,
                time,
                0,
                day,
                month,
                year,
                isLike,
                statEventIngredients
            )
            statUserEventLike(this, statEventLike, StatUserEventLike)
        } else if (whichEvent == 2) {
            val statEventLike = StatEvent(
                0,
                fkRecipeId,
                fkCustomRecipeId,
                0,
                publishedBy,
                sessionId,
                0,
                0,
                time,
                0,
                day,
                month,
                year,
                isLike,
                statEventIngredients,
                0
            )
            statUserEventView(this, statEventLike, StatUserEventView)
        } else if (whichEvent == 3) {
            val statEventLike = StatEvent(
                0,
                fkRecipeId,
                fkCustomRecipeId,
                0,
                publishedBy,
                sessionId,
                0,
                0,
                time,
                0,
                day,
                month,
                year,
                isLike,
                0,
                Interchange.name,
                0,
                statEventIngredients
            )
            statUserEventMake(this, statEventLike, StatUserEventMake)
        }
    }

    open fun statsCustomMakeEventApiCall(
        liquorItemList: ArrayList<LiquorAndMixerItemModel>,
        mixerItemList: ArrayList<LiquorAndMixerItemModel>
    ) {
        val sessionId = getPrefInt(userSessionId)
        val calendar = Calendar.getInstance()
        val day = calendar[Calendar.DATE]
        val month = calendar[Calendar.MONTH] + 1
        val year = calendar[Calendar.YEAR]
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        var statEventIngredients: java.util.ArrayList<StatEventIngredients> = java.util.ArrayList()
        statEventIngredients = getIngredientsForCustom(liquorItemList, mixerItemList)


        val statEventLike = StatEvent(
            0,
            0,
            0,
            0,
            0,
            sessionId,
            0,
            0,
            time,
            0,
            day,
            month,
            year,
            0,
            0,
            Interchange.name,
            1,
            statEventIngredients
        )
        statUserEventMake(this, statEventLike, StatUserEventMake)

    }

    open fun statUserEventLike(context: Context?, statEventLike: StatEvent?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allPostServiceCall(
            "stat/user/event/like", statEventLike!!, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun postShare(context: Context, postShareModel: PostShareModel, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.serviceCall("postshare", postShareModel, accessToken!!)
        callService(call, tag, context)
    }


    open fun statUserEventView(context: Context, statEventLike: StatEvent, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call =
            apiService.allPostServiceCall("stat/user/event/view", statEventLike, accessToken!!)
        callService(call, tag, context)
    }

    open fun postCount(context: Context, postCountModel: PostCountModel, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.serviceCall("postclicked", postCountModel, accessToken!!)
        callService(call, tag, context)
    }

    open fun statUserEventMake(context: Context?, statEventLike: StatEvent?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allPostServiceCall(
            "stat/user/event/make", statEventLike!!, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getUserPlaylistMapping(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "user/curated/playlist/mapping", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    fun updateUser(context: Context, userModelUpdate: UserModelUpdate, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.serviceCall("user/updateuser", userModelUpdate, accessToken!!)
        callService(call, tag, context)
    }

    open fun getUserFavourite(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "recipe_curated/user/GetLatestUserFavourite", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getUserInventoryBase(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "user/inventory/v1/base", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    fun getExploreVideos(context: Context, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> = apiService.allGetServiceCall("web/getvideoslink", accessToken)
        callService(call, tag!!, context)
    }

    fun getExploreCoasterVideos(context: Context, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allGetServiceCall("web/getvideoslink?deviceType=Coaster", accessToken)
        callService(call, tag!!, context)
    }

    fun getCheckCoasterConnection(context: Context, deviceName: String?, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allGetServiceCall(
                "checkCoasterConnection?deviceId=$deviceName&devicetype=android",
                accessToken
            )
        callService(call, tag!!, context)
    }

    fun getCheckBarsys360Connection(context: Context, deviceName: String?, tag: String?) {
        val accessToken: String = getPrefString(authToken)!!
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allGetServiceCall(
                "checkCoasterConnection?type=barsys360&devicetype=android&deviceId=$deviceName",
                accessToken
            )
        callService(call, tag!!, context)
    }

    fun getCommonExploreVideos(context: Context, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allGetServiceCall("getCommonVideoslink", BarsysWebAPP)
        callService(call, tag!!, context)
    }

    fun getBlogs(context: Context, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "news", accessToken!!
        )
        callService(call, tag!!, context)
    }

    fun getCommonBlogs(context: Context, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "getCommonNews", BarsysWebAPP
        )
        callService(call, tag!!, context)
    }

    open fun getRecipeApicall(context: Context, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        /* val apiService: BarsysInterfaces =
             ApiClient.clientMedyo!!.create(BarsysInterfaces::class.java)*/
        val call = apiService.allGetServiceCall(
            "recipe", accessToken!!
        )
        callService(call, tag!!, context)
    }

    open fun getCommonRecipeApicall(context: Context, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        /* val apiService: BarsysInterfaces =
             ApiClient.clientMedyo!!.create(BarsysInterfaces::class.java)*/
        val call = apiService.allGetServiceCall(
            "getCommonRecipe", BarsysWebAPP
        )
        callService(call, tag!!, context)
    }

    open fun getAllplaylist(context: Context, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "allplaylistwithrecipeid", accessToken!!
        )
        callService(call, tag!!, context)
    }

    open fun getCommonAllplaylist(context: Context, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "getAllCommonPlayListWithRecipeid", BarsysWebAPP
        )
        callService(call, tag!!, context)
    }

    open fun uploadMedia(context: Context?, tag: String?, body: MultipartBody.Part?) {
        if (context != null && !isDestroyed) {
            val accessToken = getPrefString(authToken)
            val apiService: BarsysInterfaces =
                ApiClient.client!!.create(BarsysInterfaces::class.java)
            val call: Call<JsonElement> = apiService.addMedia(body, accessToken)
            callService(call, tag!!, context)
        }
    }

    fun addUserPlaylist(context: Context, categoryPlayListsTable: UserPlayListsTable, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allPostServiceCall("user/playlist", categoryPlayListsTable, accessToken!!)
        callService(call, tag, context)

        /* val mixlistCount: Int = AppPreferences.instance.pref!!.getInt("mixlistCount", 0)
         AppPreferences.instance.editor!!.putInt("mixlistCount", mixlistCount + 1).apply()
         if (mixlistCount + 1 >= 1) {
             showDialogForRating(this)
         }*/
    }

    fun updateUserPlaylist(
        context: Context,
        categoryPlayListsTable: UserPlayListsTable,
        id: Int,
        tag: String
    ) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allPutServiceCall("user/playlist/$id", categoryPlayListsTable, accessToken)
        callService(call, tag, context)
    }

    fun addUserPlaylistRecipes(
        context: Context,
        categoryPlayListsTable: UserPlayListRecipes,
        tag: String
    ) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allPostServiceCall(
            "user/curated/playlist/mapping",
            categoryPlayListsTable,
            accessToken!!
        )
        callService(call, tag, context)
    }

    fun deleteUserPlaylistRecipes(context: Context, id: Int, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call =
            apiService.allDeleteServiceCall("user/curated/playlist/mapping/$id", accessToken!!)
        callService(call, tag, context)
    }


    open fun getMixologists(context: Context, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "user/mixologist", accessToken!!
        )
        callService(call, tag!!, context)
    }

    open fun getCommonMixologists(context: Context, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "getAllCommonUserMixologist", BarsysWebAPP
        )
        callService(call, tag!!, context)
    }

    open fun getBars(context: Context, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall(
            "getAllBarsWeb?page=1", "BarsysWebAPP"
        )
        callService(call, tag!!, context)
    }

    open fun getVersion(context: Context, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall("version", accessToken!!)
        callService(call, tag!!, context)
    }

    fun getMultipartFromUri(context: Context, uri: Uri): MultipartBody.Part? {
//        val filePath: String? = getPathFromUri(context, uri)
        val filePath: String? = getRealPathFromUri(context, uri)

        // If filePath is null, it means file not found or unsupported URI
        filePath?.let {
            val file = File(it)

            // Create RequestBody instance from file
            val requestFile = file.asRequestBody("multipart/form-data".toMediaType())

            // Create MultipartBody.Part from file request
            return MultipartBody.Part.createFormData("photo", file.name, requestFile)
        }

        // Return null if file not found or unsupported URI
        return null
    }

    fun getRecipeModels(context: Context, fkPlayList: Int, limit: Int): List<RecipeModel> {
        if (fkPlayList == 4 || fkPlayList == 5 || fkPlayList == 6 || fkPlayList == 7) {
            val integers: List<Int>
            integers = if (limit == 0) {
                AppDatabase.getDatabase(context)!!.playListRecipeDao()!!.getAllIds(fkPlayList)
            } else {
                AppDatabase.getDatabase(context)!!.playListRecipeDao()!!
                    .getAllRecipesWithLimit(fkPlayList)
            }
            return AppDatabase.getDatabase(context)!!.recipeDao()!!.getAllById(integers)
        }
        return emptyList()
    }

    private fun getPathFromUri(context: Context, uri: Uri): String? {
        var filePath: String? = null
        try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.let {
                if (it.moveToFirst()) {
                    val columnIndex = it.getColumnIndex("_data")
                    filePath = it.getString(columnIndex)
                }
                cursor.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return filePath
    }

    @SuppressLint("Range")
    fun getRealPathFromUri(context: Context, uri: Uri): String? {
        var filePath: String? = null

        // Check if the URI is a DocumentProvider URI (e.g., via Storage Access Framework)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && DocumentsContract.isDocumentUri(
                context, uri
            )
        ) {
            // Handle for Document URIs
            val docId = DocumentsContract.getDocumentId(uri)
            if (uri.authority == "com.android.providers.media.documents") {
                val split = docId.split(":")
                val type = split[0]
                val path = split[1]

                val selection = "${MediaStore.Images.Media._ID} = ?"
                val selectionArgs = arrayOf(path)

                val cursor: Cursor? = context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    arrayOf(MediaStore.Images.Media.DATA),
                    selection,
                    selectionArgs,
                    null
                )
                cursor?.use {
                    if (it.moveToFirst()) {
                        filePath = it.getString(it.getColumnIndex(MediaStore.Images.Media.DATA))
                    }
                }
            }
        } else if (uri.scheme == ContentResolver.SCHEME_FILE) {
            // If URI is a file scheme (direct file path)
            filePath = uri.path
        } else if (uri.scheme == ContentResolver.SCHEME_CONTENT) {
            // Handle content URIs
            val cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val columnIndex = it.getColumnIndex("_data")
                    if (columnIndex != -1) {
                        filePath = it.getString(columnIndex)
                    }
                }
            }
        }

        return filePath
    }

    open fun brandApicall(context: Context, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall("brand", accessToken!!)
        callService(call, tag!!, context)
    }

    open fun commonBrandApicall(context: Context, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall("getCommonBrands", BarsysWebAPP)
        callService(call, tag!!, context)
    }

    open fun getIngredientsApicall(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "ingredient", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getCommonIngredientsApicall(context: Context?, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getCommonIngredients", BarsysWebAPP
        )
        callService(call, tag!!, context!!)
    }

    open fun getIngredientMixerApicall(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        Log.d("TAG", "getIngredientMixerApicall: $accessToken")
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "ingredient/mixer", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getCommonIngredientMixerApicall(context: Context?, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getCommonIngredientMixer", BarsysWebAPP
        )
        callService(call, tag!!, context!!)
    }

    open fun garnishApicall(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "garnish", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun commonGarnishApicall(context: Context?, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getCommonGarnish", BarsysWebAPP
        )
        callService(call, tag!!, context!!)
    }

    //Glass
    open fun glassApicall(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "glass", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun commonGlassApicall(context: Context?, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getCommonGlass", BarsysWebAPP
        )
        callService(call, tag!!, context!!)
    }

    //Ice
    open fun iceApicall(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "ice", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun commonIceApicall(context: Context?, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getCommonIce", BarsysWebAPP
        )
        callService(call, tag!!, context!!)
    }

    open fun searchMapping(context: Context?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "ingredient/search/brand", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun updateMake(
        fkRecipeId: Int,
        fkCustomRecipeId: Int,
        isBase: Boolean,
        ids: java.util.ArrayList<Int>,
        isFromCreate: Int,
        completeProcess: Int,
        statEventIngredients: ArrayList<StatEventIngredients>
    ) {
        val sessionId: Int = getPrefInt(userSessionId)
        val calendar = Calendar.getInstance()
        val day = calendar[Calendar.DATE]
        val month = calendar[Calendar.MONTH] + 1
        val year = calendar[Calendar.YEAR]
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        //var statEventIngredients: java.util.ArrayList<StatEventIngredients> = ArrayList()
        var publishedBy = 0
        var isLike: Int = 0
        if (fkRecipeId != 0) {
            val recipeModel: RecipeModel =
                AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(fkRecipeId) ?: return
            recipeModel.curatedIngredientsBaseModels =
                (AppDatabase.getDatabase(this)?.curatedIngredientsBaseDao()
                    ?.getAll(fkRecipeId) as ArrayList<CuratedIngredientsBaseModel>?)!!
            recipeModel.curatedMixersBaseModels =
                AppDatabase.getDatabase(this)?.curatedIngredientsMixerDao()
                    ?.getAll(fkRecipeId) as ArrayList<CuratedMixersBaseModel>
            recipeModel.curatedIngredientsGarnishModels =
                AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                    ?.getAll(fkRecipeId) as ArrayList<CuratedIngredientsGarnishModel>
            isLike = recipeModel.likedByYou
            //statEventIngredients = getIngredients(recipeModel)
            publishedBy = AppDatabase.getDatabase(this)?.recipeDao()?.getPublishedBy(fkRecipeId)!!
        }
        for (i in statEventIngredients.indices) {
            if (isBase) {
                for (j in ids.indices) {
                    if (statEventIngredients[i].fkIngredientBase == ids[j]) {
                        statEventIngredients[i].completedPourProcess = 1
                    }
                }
            } else {
                for (j in ids.indices) {
                    if (statEventIngredients[i].fkIngredientMixer == ids[j]) {
                        statEventIngredients[i].completedPourProcess = 1
                    }
                }
            }
        }
        if (ids.size == 0) {
            for (i in statEventIngredients.indices) {
                statEventIngredients[i].completedPourProcess = 1
            }
        }

        val statEventLike = StatEvent(
            BarsysApplication.makeId,
            fkRecipeId,
            fkCustomRecipeId,
            0,
            publishedBy,
            sessionId,
            0,
            0,
            time,
            0,
            day,
            month,
            year,
            isLike,
            completeProcess,
            Interchange.name,
            isFromCreate,
            statEventIngredients
        )
        val jsonString = Gson().toJson(statEventLike)

        updateStatUserEventMake(
            this, BarsysApplication.makeId, statEventLike, UpdateStatUserEventMake
        )
    }

    fun addSearchEvent(searchTerm: String) {
        val sessionId = getPrefInt(userSessionId)

        val calendar = Calendar.getInstance()
        val day = calendar.get(Calendar.DATE)
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)
        val time = calendar.timeInMillis / 1000

        val searchModel = SearchModel(0, searchTerm, sessionId, time, day, month, year)
        addSearchEvent(this, searchModel, StatSearchEvent)
    }

    fun callSessionApi() {
        val date = System.currentTimeMillis() / 1000
        val sessionModel = SessionModel(0, "None", "None", date, 0, getPrefInt(userId))
        addSession(this, sessionModel, Session)

        /*  val isTermAcceptedB = AppPreferences.instance.pref!!.getBoolean("IsTermAccepted", false)
          if (!isTermAcceptedB) {
              istermaccepted(this, IsTermAccepted)
          }*/
    }

    fun sendLinkFormixsList(uri: Uri, context: Context) {
        val intent = Intent(Intent.ACTION_SEND)
        val shareBody =
            "Come see what mixsList I am sharing on Barsys! Tap link below to get the app $uri"
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, shareBody)
        context.startActivity(Intent.createChooser(intent, "Share MixsList"))
    }

    fun sendLinkForMixologist(uri: Uri, context: Context) {
        val intent = Intent(Intent.ACTION_SEND)
        val shareBody =
            "Come see what mixologist I am sharing on Barsys! Tap link below to get the app $uri"
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, shareBody)
        context.startActivity(Intent.createChooser(intent, "Share Mixologist"))
    }

    fun sendLinkForBars(uri: Uri, context: Context) {
        val intent = Intent(Intent.ACTION_SEND)
        val shareBody =
            "Come see what Bars I am sharing on Barsys! Tap link below to get the app $uri"
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, shareBody)
        context.startActivity(Intent.createChooser(intent, "Share Bars"))
    }

    fun sendLinkForMixlist(uri: Uri, context: Context) {
        val intent = Intent(Intent.ACTION_SEND)
        val shareBody =
            "Come see what mixlist I am sharing on Barsys! Tap link below to get the app $uri"
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, shareBody)
        context.startActivity(Intent.createChooser(intent, "Share MixsList"))
    }

    open fun addStations(context: Context?, stationModel: StationModel?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces =
            ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call: Call<JsonElement> =
            apiService.allPostServiceCall("tbl/station", stationModel!!, accessToken!!)
        callService(call, tag!!, context!!)
    }

    open fun updateStations(context: Context?, stationModel: StationModel?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces =
            ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allPutServiceCall(
            "tbl/station/" + stationModel!!.id,
            stationModel,
            accessToken
        )
        callService(call, tag!!, context!!)
    }

    fun forgotPassword(context: Context, emailAddress: String, tag: String) {
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.serviceCall("user/forgotpasswordemail?email=$emailAddress")
        callService(call, tag, context)
    }

    fun forgotPasswordphone(context: Context, phoneNumber: String, tag: String) {
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.serviceCall("user/forgotpasswordphone?phone=$phoneNumber")
        callService(call, tag, context)
    }

    open fun deleteStations(context: Context?, stationId: Int?, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces =
            ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.deleteServiceCall(
            "tbl/station/" + stationId,
            accessToken
        )
        callService(call, tag!!, context!!)
    }

    fun getStations(context: Context, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allGetServiceCall("tbl/station", accessToken!!)
        callService(call, tag, context)
    }

    fun getStationsWithDeviceName(context: Context, tag: String) {
        val accessToken = getPrefString(authToken)
        var deviceName = ""
        deviceName = getPrefString(Constants.deviceName360).toString()
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        if (deviceName.isNotEmpty()) {
            val call = apiService.allGetServiceCall("tbl/stationv1/" + deviceName, accessToken!!)
            callService(call, tag, context)
        } else {
            val call = apiService.allGetServiceCall("tbl/station", accessToken!!)
            callService(call, tag, context)
        }
    }

    open fun updateStatUserEventMake(
        context: Context, id: Int, statEventLike: StatEvent, tag: String
    ) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.allPutServiceCall("stat/user/event/make/$id", statEventLike, accessToken)
        callService(call, tag, context)
    }

    open fun addSearchEvent(context: Context, statEventLike: SearchModel, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call =
            apiService.allPostServiceCall("stat/user/event/search", statEventLike, accessToken!!)
        callService(call, tag, context)
    }

    open fun addSession(context: Context, sessionModel: SessionModel, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allPostServiceCall(
            "stat/user/app/session/information",
            sessionModel,
            accessToken!!
        )
        callService(call, tag, context)
    }

    open fun viewListForRecipe(context: Context, viewListModel: ViewListModel, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call =
            apiService.allPostServiceCall("stat/user/event/viewlist", viewListModel, accessToken!!)
        callService(call, tag, context)
    }

    open fun ingredientViewList(
        context: Context,
        viewListModel: IngredientViewListModel,
        tag: String
    ) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allPostServiceCall(
            "stat/user/ingredientevent/viewlist",
            viewListModel,
            accessToken!!
        )
        callService(call, tag, context)
    }

    open fun postViewList(context: Context, postCountListModel: PostCountListModel, tag: String) {
        val accessToken = getPrefString(authToken)
        val apiService = ApiClient.client!!.create(BarsysInterfaces::class.java)
        val call = apiService.allPostServiceCall("postview", postCountListModel, accessToken!!)
        callService(call, tag, context)
    }


    open fun getMixologistDrinks(context: Context?, id: Int, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "users/mixologist/recipe/$id", accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getCommonMixologistDrinks(context: Context?, id: Int, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getAllCommmonUserMixologistCustomRecipe/$id", BarsysWebAPP
        )
        callService(call, tag!!, context!!)
    }

    open fun getBarBySlug(context: Context?, slug: String, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getBarBySlug?slug=" + slug, "BarsysWebAPP"
        )
        callService(call, tag!!, context!!)
    }

    open fun getPlaylistsBySlug(context: Context?, slug: String, tag: String?) {
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "getPlaylistsBySlug?slug=" + slug, "BarsysWebAPP"
        )
        callService(call, tag!!, context!!)
    }

    open fun getCocktailMedyo(context: Context?, userId: String, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "medyo/recommendations/cocktail?userId=" + userId, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getPopularCocktailMedyo(context: Context?, userId: String, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "medyo/recommendations/cocktailpopular?userId=" + userId, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getWeeklyCocktailMedyo(context: Context?, userId: String, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "medyo/recommendations/cocktailpopularweeky?userId=" + userId, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getBlogsMedyo(context: Context?, userId: String, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "medyo/recommendations/blogs?userId=" + userId, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun getPopularBlogsMedyo(context: Context?, userId: String, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allGetServiceCall(
            "medyo/recommendations/blogspopular?userId=" + userId, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun deleteUserCustomRecipeApicall(context: Context?, id: Int, tag: String?) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.deleteServiceCall("user/recipe/$id", accessToken)
        callService(call, tag!!, context!!)
    }

    open fun addUserCustomRecipeApicall(
        context: Context?, postRecipeModel: PostRecipeModel, tag: String?
    ) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allPostServiceCall(
            "user/recipe", postRecipeModel, accessToken!!
        )
        callService(call, tag!!, context!!)
    }

    open fun updateUserCustomRecipeApicall(
        context: Context?, postRecipeModel: PostRecipeModel, tag: String?
    ) {
        val accessToken = getPrefString(authToken)
        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call = apiService.allPutServiceCall(
            "user/recipe/" + postRecipeModel.id, postRecipeModel, accessToken
        )
        callService(call, tag!!, context!!)
    }

    private var isDialogShowing: Boolean = false
    private fun callService(call: Call<JsonElement>, tag: String, context: Context) {
        if (!isNetworkConnected(context)) {
            if (context is Activity && !context.isDestroyed) {
                showMessage(context, context.resources.getString(R.string.no_internet_message))
                return
            }
        }

        val strings = homePageTags()
        val loginStrings = loginTagsTags()

        if (myProgressDialog == null || !myProgressDialog!!.isShowing) {
            if (context is Activity && context !is WelcomeActivity && !context.isDestroyed && tag != PostUserFavoritesApiCall && tag != PostShareApiCall && tag != LikePostApiCall && tag != PostCountApiCall && !strings.contains(
                    tag
                ) && !tag.startsWith(PlayListApiCall)
            ) {
                if (tag.startsWith("magentoUser") || loginStrings.contains(tag) || context !is HomeActivity) {
                    myProgressDialog = MyProgressDialog.show(context, "", "")
                }
            }
        }

        this.context = context
        call.enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                if (context !is Activity || !context.isDestroyed) {
                    Log.d("Progreesss", "REACHED TAG $tag")

                    if (tag != PostUserFavoritesApiCall && tag != PostShareApiCall && tag != LikePostApiCall && tag != PostCountApiCall && !strings.contains(
                            tag
                        ) && !tag.startsWith(PlayListApiCall) && (loginStrings.contains(tag) || context !is HomeActivity)
                    ) {
                        dismissProgressBar(context)
                    }

                    if (response.isSuccessful) {
                        when (tag) {
                            Session -> {
                                val sessionModel = SessionModel.getSession(response.body()!!)
                                setPrefInt(userSessionId, sessionModel.id)
                                return
                            }

                            "feedback", "pushNotification", "blogsReadModel" -> return
                        }

                        val responseString = response.body()?.toString()
                        val jsonElement = JsonParser.parseString(responseString)
                        Log.e("jsonElement", "onResponse:== $jsonElement  $tag")
                        /*if (tag == PostUserFavoritesApiCall || tag == StatUserEventLike) {
                            return
                        }*/
                        if (tag.equals(ViewListForRecipe, ignoreCase = true)) {
                            isCountRecipeApiCall = true
                            val recipeCountModels = getRecipeList(response.body()!!)
                            // Delete only data which is uploaded.
                            recipeCountModels.let {
                                if (it.isNotEmpty()) {
                                    for (recipeCountModel in it) {
                                        AppDatabase.getDatabase(context)!!.recipeCountDao()!!
                                            .deleteForId(recipeCountModel.fkRecipeDisp)
                                    }
                                }
                            }
                        } else if (tag.equals(IngredientViewList, ignoreCase = true)) {
                            isCountIngredientApiCall = true
                            val ingredientCountModelList = getIngredientList(response.body()!!)
                            // Delete only data which is uploaded.
                            ingredientCountModelList.let {
                                if (it.isNotEmpty()) {
                                    for (ingredientCountModel in it) {
                                        when {
                                            ingredientCountModel.fkIngredientBase != 0 -> {
                                                val ingredientCountModelBase =
                                                    AppDatabase.getDatabase(context)!!
                                                        .ingredientCountDao()!!
                                                        .getBase(ingredientCountModel.fkIngredientBase)
                                                ingredientCountModelBase.let {
                                                    AppDatabase.getDatabase(context)!!
                                                        .ingredientCountDao()!!.delete(it)
                                                }
                                            }

                                            ingredientCountModel.fkIngredientGarnish != 0 -> {
                                                val ingredientCountModelGarnish =
                                                    AppDatabase.getDatabase(context)!!
                                                        .ingredientCountDao()!!
                                                        .getGarnish(ingredientCountModel.fkIngredientGarnish)
                                                ingredientCountModelGarnish.let {
                                                    AppDatabase.getDatabase(context)!!
                                                        .ingredientCountDao()!!.delete(it)
                                                }
                                            }

                                            ingredientCountModel.fkIngredientMixer != 0 -> {
                                                val ingredientCountModelMixer =
                                                    AppDatabase.getDatabase(context)!!
                                                        .ingredientCountDao()!!
                                                        .getMixer(ingredientCountModel.fkIngredientMixer)
                                                ingredientCountModelMixer.let {
                                                    AppDatabase.getDatabase(context)!!
                                                        .ingredientCountDao()!!.delete(it)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (tag.equals(PostViewList, ignoreCase = true)) {
                            isCountPostApiCall = true
                            val postCountModelList = getPostCountList(response.body()!!)
                            // Delete only data which is uploaded.
                            postCountModelList.let {
                                if (it.isNotEmpty()) {
                                    for (postCountModel in it) {
                                        val postCountModelToDelete =
                                            AppDatabase.getDatabase(context)!!.postCountDao()!!
                                                .getPost(
                                                    postCountModel.fk_post_id,
                                                    postCountModel.post_type!!.toInt()
                                                )
                                        postCountModelToDelete?.let {
                                            AppDatabase.getDatabase(context)!!.postCountDao()!!
                                                .delete(it)
                                        }
                                    }
                                }
                            }
                        }

                        val responseInterface = context as? ResponseInterface
                        responseInterface?.success(response.body(), tag)
                        if (tag == "verifyPhone") {
                            if (!jsonElement.asBoolean) {
                                Toast.makeText(this@BaseActivity, "Invalid Mobile No. or Mobile No. not exist.", Toast.LENGTH_LONG).show()
                            }
                        }
                        Log.e("TAG", "onResponse: here is my response   $tag")
                    } else {
                        val responseBody = response.errorBody()
                        try {
                            if (responseBody != null) {
                                val jObjError = JSONObject(responseBody.string())
                                if (tag.equals("loginV1")) {
                                    val responseInterface = context as? ResponseInterface
                                    responseInterface?.error(jObjError.getString("msg"), tag)
                                } else if (tag.equals(Constants.FreeMixOrderCall)) {
                                    Log.d("TAG", "onResponse: ${jObjError.getString("msg")} $tag")
                                } else {
                                    //   if (tag != "loginApiCall") {
                                    /*when {
                                        //  jObjError.has("error") && jObjError.getString("error") == "Accesstoken Invalid" -> logout()
                                        jObjError.has("msg") -> showMessage(
                                            context, jObjError.getString("msg")
                                        )

                                        jObjError.has("message") -> showMessage(
                                            context, jObjError.getString("message")
                                        )
                                    }*/
                                    //  }
                                }


                            }
                        } catch (e: Exception) {
                            showConnectDialog(context, 2)
                            e.printStackTrace()
                        }
                    }
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                if (context is Activity && !context.isDestroyed) {
                    if (!showConnectionDialog(context, 1)) {
                        return
                    }
                }
                Log.d("Progreesss", "REACHED FAILED TAG $tag")
                if (loginStrings.contains(tag) || context !is HomeActivity) {
                    dismissProgressBar(context)
                }
            }
        })
    }

    interface InternetDisconnected {
        fun onDisconnection()
    }

    fun showConnectionDialog(context: Context, showForWhich: Int): Boolean {
        println("Barsys:::::: isNetworkConnected:::::: ${isNetworkConnected(this)}")
        return if (!isNetworkConnected(context)) {
            showConnectDialog(context, showForWhich)
            false
        } else {
            true
        }
    }

    fun showConnectDialog(context: Context, showForWhich: Int) {
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_internet_connnectivity, null, false)
        val dialog = Dialog(context)
        dialog.window?.setBackgroundDrawableResource(R.color.transparant)
        dialog.setContentView(dialogView)
        dialog.setCancelable(false)
        val retryButton = dialogView.findViewById<Button>(R.id.btnRetry)
        val tvMessage = dialogView.findViewById<TextView>(R.id.tvMessage)
        HomeActivity.isApiFailed = true
        if (showForWhich == 1) {
            tvMessage.text = context.getString(R.string.something_went_wrong)
        } else if (showForWhich == 2) {
            tvMessage.text = context.getString(R.string.something_went_wrong)
        }
        retryButton.setOnClickListener {
            isDialogShowing = false
            if (context is InternetDisconnected) {
                context.onDisconnection()
            }
            dialog.dismiss()
        }
        dialog.dismiss()
        if (!isDialogShowing) {
            isDialogShowing = true
            dialog.show()
        }
    }

    fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
    }

    private fun homePageTags(): ArrayList<String> {
        val strings = ArrayList<String>()
        strings.add(IngredientsApiCall)
        strings.add(IngredientsBrandCall)
        strings.add(SearchMappingApiCall)
        strings.add(GarnishApiCall)
        strings.add(GlassApiCall)
        strings.add(IceApiCall)
        //strings.add(RecipeApiCall)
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
        //strings.add(GetUserFavoritesApiCall)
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
        //strings.add(UserRecipeGetApiCall)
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
        strings.add(PutStations)
        strings.add(PostStations)
        strings.add(DeleteStations)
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

    private fun loginTagsTags(): ArrayList<String> {
        val strings = ArrayList<String>()
        strings.add("loginV1")
        strings.add("verifyPhoneAcc")
        strings.add("verifyPhone")
        strings.add("signupOtp")
        strings.add("signupApiCall")
        strings.add("updateUser")
        strings.add("updateUserForName")
        strings.add(Constants.GetPreferenceQuestion)
        strings.add(Constants.AddPreferenceQuestion)
        strings.add(Constants.AddLastPreferenceQuestion)
        strings.add(Constants.GetLastPreferenceQuestion)
        return strings
    }

    fun dismissProgressBar(context: Context) {
        Log.e("Barsys_Logs::::", "Dialog Dismissing.")
        try {
            if (::context.isInitialized && !(context as Activity).isDestroyed && !context.isFinishing && myProgressDialog != null && myProgressDialog!!.isShowing) {
                myProgressDialog!!.dismiss()
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    fun logout() {
        AppPreferences.instance.editor!!.clear().apply()
        setPrefBoolean(introScreens, true)
        AppDatabase.getDatabase(this)!!.clearAllTables()
        UAirship.shared().contact.reset()
        LoginFlowDialogs.confirmCodeDialog = null
        val intent = Intent(this, HomeActivity::class.java)
        // intent.putExtra("isFromLogin", true)
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finishAffinity()
    }

    open fun startUplaod() {
        Handler(Looper.getMainLooper()).postDelayed(
            { OTAUploadCode().performCode(this@BaseActivity) }, 5000
        )
    }

    open fun logMessage(message: String?) {
        Log.d("====GGGGGGGGG====", message!!)
    }

    open fun bluetoothClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(
                    activity!!, Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    activity!!, BLUETOOTH_PERMISSIONS_S1, 24
                )
                return
            }
        }
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (!bluetoothAdapter.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivityForResult(enableBtIntent, 1)
        } else {
            Log.d("TAG", "bluetoothClick: ${mBindedService != null}, ${mBindedService!!.btConnect}")
            if (mBindedService != null && mBindedService!!.btConnect) {
                val availableMachinesDialog = AvailableMachinesDialog(
                    hashMap, applicationContext, mBindedService, activity
                )
                availableMachinesDialog.isCancelable = false
                availableMachinesDialog.show(activity!!.fragmentManager, "")
            } else {
                startSearchForBluetooth()
            }
        }
    }

    open fun startSearchForBluetooth() {
        if (BluetoothAdapter.getDefaultAdapter().isEnabled) {
            if (checkPermission()) {
                if (!checkGPSStatus(activity!!)) {
                    Toast.makeText(
                        activity!!, "Please enable GPS to find coaster", Toast.LENGTH_SHORT
                    ).show()
                    val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                    startActivityForResult(intent, 29)
                    return
                }
                if (isMyServiceRunning(BluetoothService::class.java, this)) {
                    stopService(Intent(this, BluetoothService::class.java))
                }
                if (Build.VERSION.SDK_INT >= 34 && ContextCompat.checkSelfPermission(
                        this, Manifest.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE),
                        181
                    )
                    return
                }
                if (BarsysApplication.whichDeviceSelect != -1) {
                    val serviceIntent = Intent(
                        this, BluetoothService::class.java
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent)
                    } else {
                        startService(serviceIntent)
                    }
                }
            } else {
                askPermission()
            }
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    open fun setOnResume() {
        if (mBindedService != null) {
            mBindedService!!.activity = this
        } else {
            mBindedService = BLservice()
            mBindedService!!.activity = this
            mBindedService!!.btConnect = false
            mBindedService!!.isCancellDrink = false
            //connectedDeviceName = mBindedService!!.getName()
        }
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
        filter.addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
        filter.addAction(ACTION_GATT_CONNECTED)
        filter.addAction(ACTION_GATT_DISCONNECTED)
        filter.addAction(ACTION_DEVICE_FOUND)
        filter.addAction(SEND_DATA)
        filter.addAction(READ_DATA)
        filter.addAction(ACTION_DEVICE_NOT_FOUND)
        filter.addAction(ACTION_MACHINE_RESET)
        filter.addAction(RECONNECT_FOR_UPDATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
        isRegistered = true
    }

    private val receiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (action != null && action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                when (state) {
                    BluetoothAdapter.STATE_OFF -> if (mBindedService != null) {
                    }

                    BluetoothAdapter.STATE_TURNING_OFF -> {}
                    BluetoothAdapter.STATE_ON -> if (mBindedService != null) {
                    }

                    BluetoothAdapter.STATE_TURNING_ON -> {}
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isRegistered) {
            return
        }

        try {
            isRegistered = false
            unregisterReceiver(receiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    open fun checkGPSStatus(context: Context): Boolean {
        val manager = context.getSystemService(LOCATION_SERVICE) as LocationManager?
        var statusOfGPS = false
        if (manager != null) {
            statusOfGPS = manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }
        return statusOfGPS
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 22) {
            for (i in permissions.indices) {
                val permission = permissions[i]
                val grantResult = grantResults[i]
                if (permission == Manifest.permission.ACCESS_COARSE_LOCATION) {
                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        startSearchForBluetooth()
                    } else {
                        val showRationale = shouldShowRequestPermissionRationale(permission)
                        if (!showRationale) {
                            Toast.makeText(
                                activity,
                                "Please enable Location Permission from Settings",
                                Toast.LENGTH_SHORT
                            ).show()
                            return
                        }
                        ActivityCompat.requestPermissions(
                            activity!!, arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ), 22
                        )
                    }
                }
            }
        } else if (requestCode == 24) {
            for (i in permissions.indices) {
                val permission = permissions[i]
                val grantResult = grantResults[i]
                if (permission == Manifest.permission.BLUETOOTH_CONNECT) {
                    if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                        if (!bluetoothAdapter.isEnabled) {
                            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                            if (ActivityCompat.checkSelfPermission(
                                    this, Manifest.permission.BLUETOOTH_CONNECT
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                return
                            }
                            startActivityForResult(enableBtIntent, 1)
                        } else {
                            if (mBindedService != null && mBindedService!!.btConnect) {
                                val availableMachinesDialog = AvailableMachinesDialog(
                                    hashMap, applicationContext, mBindedService, activity
                                )
                                availableMachinesDialog.isCancelable = false
                                availableMachinesDialog.show(activity!!.fragmentManager, "")
                            } else {
                                startSearchForBluetooth()
                            }
                        }
                    } else {
                        val showRationale = shouldShowRequestPermissionRationale(permission)
                        if (!showRationale) {
                            /* Toast.makeText(
                                 activity,
                                 "Please enable Nearby devices permission from Settings",
                                 Toast.LENGTH_SHORT
                             ).show()*/
                            Constants.showSettingsAlertDialogForNearBy(this, packageName)
                            return
                        }
                        ActivityCompat.requestPermissions(
                            activity!!, BLUETOOTH_PERMISSIONS_S1, 24
                        )
                    }
                }
            }
        } else if (requestCode == 23) {
            var count = 0
            for (i in permissions.indices) {
                val permission = permissions[i]
                val grantResult = grantResults[i]
                if (permission == Manifest.permission.ACCESS_COARSE_LOCATION) {
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        val showRationale = shouldShowRequestPermissionRationale(permission)
                        if (!showRationale) {
                            Toast.makeText(
                                activity,
                                "Please enable Location Permission from Settings",
                                Toast.LENGTH_SHORT
                            ).show()
                            return
                        }
                    } else {
                        count = count.plus(1)
                    }
                } else if (permission == Manifest.permission.BLUETOOTH_CONNECT) {
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        val showRationale = shouldShowRequestPermissionRationale(permission)
                        if (!showRationale) {
                            /*Toast.makeText(
                                activity,
                                "Please enable Nearby devices permission from Settings",
                                Toast.LENGTH_SHORT
                            ).show()*/
                            Constants.showSettingsAlertDialogForNearBy(this, packageName)
                            return
                        }
                    } else {
                        count = count.plus(1)
                    }
                } else if (permission == Manifest.permission.BLUETOOTH_SCAN) {
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        val showRationale = shouldShowRequestPermissionRationale(permission)
                        if (!showRationale) {
                            /*Toast.makeText(
                                activity,
                                "Please enable Nearby devices permission from Settings",
                                Toast.LENGTH_SHORT
                            ).show()*/
                            Constants.showSettingsAlertDialogForNearBy(this, packageName)
                            return
                        }
                    } else {
                        count = count.plus(1)
                    }
                } else if (permission == Manifest.permission.ACCESS_FINE_LOCATION) {
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        val showRationale = shouldShowRequestPermissionRationale(permission)
                        if (!showRationale) {
                            Toast.makeText(
                                activity,
                                "Please enable Location Permission from Settings",
                                Toast.LENGTH_SHORT
                            ).show()
                            return
                        }
                    } else {
                        count = count.plus(1)
                    }
                }
            }
            if (count == permissions.size) {
                startSearchForBluetooth()
            } else {
                ActivityCompat.requestPermissions(
                    activity!!, BLUETOOTH_PERMISSIONS_S, 23
                )
            }
        }
    }

    open fun isMyServiceRunning(serviceClass: Class<*>, context: Context): Boolean {
        val manager = context.getSystemService(ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }


    private fun getIngredients(recipeModel: RecipeModel): java.util.ArrayList<StatEventIngredients> {
        val statEventIngredients = java.util.ArrayList<StatEventIngredients>()
        if (recipeModel.curatedIngredientsBaseModels != null) {
            for (i in 0 until recipeModel.curatedIngredientsBaseModels.size) {
                val brand: Int = AppDatabase.getDatabase(this)?.searchMappingDao()
                    ?.getBaseBrandId(recipeModel.curatedIngredientsBaseModels[i].fkIngredientBase)!!

                val statEventIngredient = StatEventIngredients(
                    0,
                    getPrefInt(userId),
                    recipeModel.curatedIngredientsBaseModels[i].fkIngredientBase,
                    recipeModel.curatedIngredientsBaseModels[i].baseQuantValue,
                    "0",
                    0,
                    0.0,
                    "0",
                    0,
                    0.0,
                    "0",
                    0,
                    recipeModel.fkPublishedBy,
                    0,
                    0,
                    0,
                    recipeModel.likedByYou,
                    brand,
                    0,
                    0
                )
                statEventIngredients.add(statEventIngredient)
            }
        }
        if (recipeModel.curatedMixersBaseModels != null) {
            for (i in 0 until recipeModel.curatedMixersBaseModels.size) {
                val brand: Int = AppDatabase.getDatabase(this)?.searchMappingDao()?.getMixerBrandId(
                    recipeModel.curatedMixersBaseModels[i].fkIngredientMixer
                )!!
                val statEventIngredient = StatEventIngredients(
                    0,
                    getPrefInt(userId),
                    0,
                    0.0,
                    "0",
                    recipeModel.curatedMixersBaseModels[i].fkIngredientMixer,
                    recipeModel.curatedMixersBaseModels[i].mixerQuantValue,
                    "0",
                    0,
                    0.0,
                    "0",
                    0,
                    recipeModel.fkPublishedBy,
                    0,
                    0,
                    0,
                    recipeModel.likedByYou,
                    brand,
                    0,
                    0
                )
                statEventIngredients.add(statEventIngredient)
            }
        }
        if (recipeModel.curatedIngredientsGarnishModels != null) {
            for (i in 0 until recipeModel.curatedIngredientsGarnishModels.size) {
                val statEventIngredient = StatEventIngredients(
                    0,
                    getPrefInt(userId),
                    0,
                    0.0,
                    "0",
                    0,
                    0.0,
                    "0",
                    recipeModel.curatedIngredientsGarnishModels[i].fkIngredientGarnish,
                    recipeModel.curatedIngredientsGarnishModels[i].garnishQuantValue,
                    java.lang.String.valueOf(
                        recipeModel.curatedIngredientsGarnishModels[i].garnishQuantMetric
                    ),
                    0,
                    recipeModel.fkPublishedBy,
                    0,
                    0,
                    0,
                    recipeModel.likedByYou,
                    0,
                    0,
                    0
                )
                statEventIngredients.add(statEventIngredient)
            }
        }
        return statEventIngredients
    }

    private fun getIngredientsForCustom(
        liquorItemList: ArrayList<LiquorAndMixerItemModel>,
        mixerItemList: ArrayList<LiquorAndMixerItemModel>
    ): java.util.ArrayList<StatEventIngredients> {
        val statEventIngredients = java.util.ArrayList<StatEventIngredients>()
        if (liquorItemList != null) {
            for (i in 0 until liquorItemList.size) {
                val brand: Int = AppDatabase.getDatabase(this)?.searchMappingDao()
                    ?.getBaseBrandId(liquorItemList[i].id)!!

                val statEventIngredient = StatEventIngredients(
                    0,
                    getPrefInt(userId),
                    liquorItemList[i].id,
                    liquorItemList[i].qty,
                    "0",
                    0,
                    0.0,
                    "0",
                    0,
                    0.0,
                    "0",
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    brand,
                    0,
                    0
                )
                statEventIngredients.add(statEventIngredient)
            }
        }
        if (mixerItemList != null) {
            for (i in 0 until mixerItemList.size) {
                val brand: Int = AppDatabase.getDatabase(this)?.searchMappingDao()?.getMixerBrandId(
                    mixerItemList[i].id
                )!!
                val statEventIngredient = StatEventIngredients(
                    0,
                    getPrefInt(userId),
                    0,
                    0.0,
                    "0",
                    mixerItemList[i].id,
                    mixerItemList[i].qty,
                    "0",
                    0,
                    0.0,
                    "0",
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    brand,
                    0,
                    0
                )
                statEventIngredients.add(statEventIngredient)
            }
        }

        return statEventIngredients
    }

    open fun showToast(message: String?) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    open fun parseLoginSignupGoogle(jsonElement: JsonElement?) {
        if (jsonElement != null) {
            val authenticationToken = getJsonString(jsonElement.asJsonObject, "authenticationToken")
            if (authenticationToken.equals("", ignoreCase = true)) {
                val msg = getJsonString(jsonElement.asJsonObject, "msg")
                showToast(msg)
            } else {
                setPrefString(authToken, authenticationToken)
                val user = getJsonObject(jsonElement.asJsonObject, "user")
                if (user != null) {
                    val getUser: UserModelUpdate = UserModelUpdate.getUser(jsonElement) ?: return
                    val id = getJsonInt(user, "id")
                    val username = getJsonString(user, "username")
                    val email = getJsonString(user, "email")
                    val phone_number = getJsonString(user, "phone_number")
                    val is_phone_verify = getJsonInt(user, "is_phone_verify")
                    val dateOfBirth: Long = getJsonLong(user, "dateOfBirth")
                    val usertype = getJsonInt(user, "usertype")
                    val hasHardware = getJsonInt(user, "hasHardware")
                    val isPreferenceQuestionDone = getJsonInt(user, "isPreferenceQuestionDone")
                    val magentoStoreUserId = getJsonInt(user, "magentoStoreUserId")
                    val userImage = getJsonString(user, "userDisplayImage")

                    setPrefInt(userId, id)
                    //setPrefString(userName, username)
                    setPrefString(emailAddress, email)
                    setPrefInt(userType, usertype)
                    setPrefInt(userHardware, hasHardware)
                    setPrefInt(usermagentoStoreUserId, magentoStoreUserId)
                    setPrefString(userDisplayImage, userImage)
                    setPrefString(phoneNumber, phone_number)
                    setPrefString(userEmail, email)
                    //setPrefLong(userDob, dateOfBirth)
                    // updateDeviceToken(this, "accessTokenUpdate")

                    if (isPreferenceQuestionDone == 1) {
                        setPrefBoolean(Constants.preferenceOne, true)
                        setPrefBoolean(Constants.preferenceTwo, true)
                    }
                    if (is_phone_verify == 0) {
                        val intent = Intent(this, LoginActivity::class.java)
                        intent.putExtra("isFromUserMigrationLogin", true)
                        intent.putExtra("phone_number", phone_number)
                        intent.putExtra("is_phone_verify", is_phone_verify)
                        startActivity(intent)
                    } else {
                        showToast(this.resources.getString(R.string.str_user_migration_are_already_completed))
                    }


                    /* if (phone_number.equals("", ignoreCase = true) || dateOfBirth == 0L) {
                         if (dateOfBirth == 0L) {
                             val intent = Intent(
                                 this, DOBActivity::class.java
                             )
                             intent.putExtra("isGoogleLogin", true)
                             intent.putExtra("isFromLogin", true)
                             intent.putExtra("getUser", getUser)
                             intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                             startActivity(intent)
                             finish()
                         } else {
                             val intent = Intent(
                                 this, LoginActivity::class.java
                             )
                             intent.putExtra("dateOfBirth", dateOfBirth)
                             intent.putExtra("isGoogleLogin", true)
                             intent.putExtra("isFromLogin", true)
                             intent.putExtra("getUser", getUser)
                             intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                             startActivity(intent)
                             finish()
                         }
                     } else {
                         val intent = Intent(this, HomeActivity::class.java)
                         intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                         startActivity(intent)
                         finish()
                     }*/
                }
            }
        }
    }

    open fun parseLoginSignup(
        jsonElement: JsonElement?,
        isFromLogin: Boolean,
        phoneString: String,
        isFromUserMigrationLogin: Boolean = false
    ) {
        if (jsonElement != null) {
            val authenticationToken: String =
                getJsonString(jsonElement.asJsonObject, "authenticationToken")
            if (authenticationToken.equals("", ignoreCase = true)) {
                val msg = getJsonString(jsonElement.asJsonObject, "msg")
                showToast(msg)
            } else {
                setPrefString(authToken, authenticationToken)

                val getUser: UserModelUpdate = UserModelUpdate.getUser(jsonElement) ?: return

                val user: JsonObject? = getJsonObject(jsonElement.asJsonObject, "user")
                if (user != null) {
                    val id: Int = getJsonInt(user, "id")
                    val username: String = getJsonString(user, "username")
                    val email: String = getJsonString(user, "email")
                    val usertype: Int = getJsonInt(user, "usertype")
                    val hasHardware: Int = getJsonInt(user, "hasHardware")
                    val magentoStoreUserId: Int = getJsonInt(user, "magentoStoreUserId")
                    val phone_number = getJsonString(user, "phone_number")
                    val is_phone_verify = getJsonInt(user, "is_phone_verify")
                    val dateOfBirth: Long = getJsonLong(user, "dateOfBirth")
                    val userImage = getJsonString(user, "userDisplayImage")
                    val is_user_migration_dob_updated =
                        getJsonString(user, "is_user_migration_dob_updated")
                    val is_user_migration_user_name_updated =
                        getJsonString(user, "is_user_migration_user_name_updated")
                    val isPreferenceQuestionDone = getJsonInt(user, "isPreferenceQuestionDone")
                    val isPreferenceQuestionAnswerArray =
                        getJsonArray(user, "isPreferenceQuestionAnswer")

                    setPrefInt(userId, id)
                    setPrefString(userDisplayImage, userImage)
                    setPrefString(phoneNumber, phone_number)
                    setPrefString(userEmail, email)
                    setPrefInt(userType, usertype)
                    setPrefInt(userHardware, hasHardware)
                    setPrefInt(usermagentoStoreUserId, magentoStoreUserId)
                    val introScreen: Boolean = getPrefBoolean(introScreens)
                    updateDeviceToken(this, "accessTokenUpdate")

                    if (!isFromUserMigrationLogin) {

                        if (is_user_migration_dob_updated.equals("1")) {
                            setPrefLong(userDob, dateOfBirth)
                        }
                        if (is_user_migration_user_name_updated.equals("1")) {
                            setPrefString(userName, username)
                        }

                        if (isPreferenceQuestionDone == 1) {
                            setPrefBoolean(Constants.preferenceOne, true)
                            setPrefBoolean(Constants.preferenceTwo, true)
                        }
                    }

                    if (isFromLogin && !isFromUserMigrationLogin) {
                        Log.d("TAG", "parseLoginSignup: Inside Is From Login")
                        setPrefBoolean(codeVerified, false)
                        verifyphonenumber(this, phoneString, "verifyPhoneAcc", authenticationToken)
                        return
                    } else {
                        if (isFromUserMigrationLogin) {
                            if (is_phone_verify == 0) {
                                val intent = Intent(this, LoginActivity::class.java)
                                intent.putExtra("isFromUserMigrationLogin", true)
                                intent.putExtra("phone_number", phone_number)
                                intent.putExtra("is_phone_verify", is_phone_verify)
                                startActivity(intent)
                            } else {
                                showToast(this.resources.getString(R.string.str_user_migration_are_already_completed))
                            }
                            return
                        }
                    }

                    /*if (*//*phone_number.equals("", ignoreCase = true) || *//*dateOfBirth == 0L) {
                        if (dateOfBirth == 0L) {
                            val intent = Intent(
                                this, DOBActivity::class.java
                            )
                            intent.putExtra("isGoogleLogin", true)
                            intent.putExtra("isFromLogin", true)
                            intent.putExtra("getUser", getUser)
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                            finish()
                        }*//* else {
                            val intent = Intent(
                                this,
                                LoginActivity::class.java
                            )
                            intent.putExtra("dateOfBirth", dateOfBirth)
                            intent.putExtra("isGoogleLogin", true)
                            intent.putExtra("isFromLogin", true)
                            intent.putExtra("getUser", getUser)
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                            finish()
                        }*//*
                    } else {*/

                    if (isFromLogin) {
                        val intent = Intent(this, HomeActivity::class.java)
                        intent.putExtra("fromLoginFlow", true)
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        finish()
                    } else {
                        /*val intent = Intent(this, DOBActivity::class.java)
                        intent.putExtra("isFromLogin", isFromLogin)
                        intent.putExtra("phoneNumber", phone_number)
                        startActivity(intent)
                        finish()*/
                        LoginFlowDialogs.dateOfBirthDialog(this)
                    }
                    //}
                }
            }
        }
    }

    open fun requestAccessToken(googleAccount: GoogleSignInAccount): String {
        val policy = ThreadPolicy.Builder().permitAll().build()
        StrictMode.setThreadPolicy(policy)
        val mAccessToken: String
        var conn: HttpURLConnection? = null
        var os: OutputStream? = null
        var `is`: InputStream? = null
        var isr: InputStreamReader? = null
        var br: BufferedReader? = null

        // https://accounts.google.com/o/oauth2/auth
        try {
            val url = URL("https://www.googleapis.com/oauth2/v4/token")
            conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.useCaches = false
            conn.doInput = true
            conn.doOutput = true
            conn.connectTimeout = 3000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

            //.append("client_secret=").append("X9f1VRSH6SyLPqj21IDbsG5n").append('&')
            val b = StringBuilder()
            b.append("code=").append(googleAccount.serverAuthCode).append('&').append("client_id=")
                .append(clientId).append('&').append("client_secret=")
                .append("5C3_9C3k6ek2dWHtYvl4MqOk").append('&').append("redirect_uri=").append("")
                .append('&').append("grant_type=").append("authorization_code")
            val postData = b.toString().toByteArray(StandardCharsets.UTF_8)
            os = conn.outputStream
            os.write(postData)
            val responseCode = conn.responseCode
            if (200 <= responseCode && responseCode <= 299) {
                `is` = conn.inputStream
                isr = InputStreamReader(`is`)
                br = BufferedReader(isr)
            } else {
                Log.d("Error:", conn.responseMessage)
                return ""
            }
            b.setLength(0)
            var output: String?
            while (br.readLine().also { output = it } != null) {
                b.append(output)
            }
            val jsonResponse = JSONObject(b.toString())
            mAccessToken = jsonResponse.getString("access_token")

            //googleCall(this, googleAccount.getEmail(), googleAccount.getGivenName(), mAccessToken, Constants.GoogleApiCall);
            return mAccessToken
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        } finally {
            if (os != null) {
                try {
                    os.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            if (`is` != null) {
                try {
                    `is`.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            if (isr != null) {
                try {
                    isr.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            if (br != null) {
                try {
                    br.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            conn?.disconnect()
        }
        return ""
    }

    open fun createDyanmicLink(
        recipeId: Int,
        recipeType: Int,
        mixologist: Int,
        recipeName: String,
        description: String,
        imageUrl: String,
        context: Context?
    ) {

        if (context != null) {
            var myProgressDialog: MyProgressDialog? = null
            if (!(context as Activity).isDestroyed) {
                myProgressDialog = MyProgressDialog.show(context, "", "")
            }
            val finalMyProgressDialog = myProgressDialog
            FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLink(Uri.parse("https://thebarsys.com/recipe?recipeId=$recipeId&recipeType=$recipeType&mixologistId=$mixologist"))
                .setDomainUriPrefix("https://barsysc.page.link").setSocialMetaTagParameters(
                    DynamicLink.SocialMetaTagParameters.Builder().setTitle(recipeName)
                        .setDescription(
                            Html.fromHtml(description).toString()
                        ).setImageUrl(
                            Uri.parse(imageUrl)
                        ).build()
                ).setAndroidParameters(
                    DynamicLink.AndroidParameters.Builder().build()
                ) // Open links with com.example.ios on iOS
                .setIosParameters(
                    DynamicLink.IosParameters.Builder("com.Barsys.Test").build()
                ).buildShortDynamicLink().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        if (task.result != null) {
                            val shortLink: Uri? = task.result.shortLink
                            if (shortLink != null) {
                                sendLink(shortLink, context)
                            }
                        }
                    }
                    if (!context.isDestroyed && finalMyProgressDialog != null && finalMyProgressDialog.isShowing) {
                        finalMyProgressDialog.dismiss()
                    }
                }
        }
    }

    open fun createDyanmicLinkForAll(
        id: Int,
        type: String,
        recipeName: String,
        description: String,
        imageUrl: String,
        context: Context,
        slugName: String
    ) {
        when (type) {
            "recipe" -> {
                sendLink(
                    Uri.parse("https://deeplinking-ci-47447659942.us-central1.run.app/recipe?slug=$slugName"),
                    context
                )
            }

            "mixologist" -> {
                sendLinkForMixologist(
                    Uri.parse("https://deeplinking-ci-47447659942.us-central1.run.app/mixologist?slug=$slugName"),
                    context
                )
            }

            "mixlist" -> {
                sendLinkForMixlist(
                    Uri.parse("https://deeplinking-ci-47447659942.us-central1.run.app/?slug=$slugName"),
                    context
                )
            }

            "bars" -> {
                sendLinkForBars(
                    Uri.parse("https://deeplinking-ci-47447659942.us-central1.run.app/bars_and_brands?slug=$slugName"),
                    context
                )
            }
        }
    }

    private fun sendLink(uri: Uri, context: Context) {
        val intent = Intent(Intent.ACTION_SEND)
        val shareBody =
            "Come see what cocktail recipe I am sharing on Barsys! Tap link below to get the app $uri"
        intent.setType("text/plain")
        intent.putExtra(Intent.EXTRA_TEXT, shareBody)
        context.startActivity(Intent.createChooser(intent, "Share Recipe"))
    }

    fun createCustomRecipeModel(
        mixerItemList: ArrayList<LiquorAndMixerItemModel>,
        liquorItemList: ArrayList<LiquorAndMixerItemModel>
    ): RecipeModel {

        val recipeModel = RecipeModel()

        for (mx in mixerItemList) {
            val curatedMixersBaseModels = CuratedMixersBaseModel()
            curatedMixersBaseModels.id = mx.id
            curatedMixersBaseModels.name = mx.title
            curatedMixersBaseModels.mixerQuantValue = mx.qty
            curatedMixersBaseModels.fkIngredientMixer = mx.id
            recipeModel.curatedMixersBaseModels.add(curatedMixersBaseModels)
        }

        for (lq in liquorItemList) {
            val curatedMixersBaseModels = CuratedIngredientsBaseModel()
            curatedMixersBaseModels.id = lq.id
            curatedMixersBaseModels.name = lq.title
            curatedMixersBaseModels.baseQuantValue = lq.qty
            curatedMixersBaseModels.fkIngredientBase = lq.id
            recipeModel.curatedIngredientsBaseModels.add(curatedMixersBaseModels)
        }

        recipeModel.name = "Custom Recipe"
        recipeModel.isFromCreate = 1

        return recipeModel
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SMS_CODE_RETRIVE && resultCode == RESULT_OK && data != null) {
            Log.e("checkWhichAc", "base: ")
            val message = data.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE)
            if (!message.isNullOrEmpty()) {
                LoginFlowDialogs.addOtp(message)
            }
        }
    }

    fun registerScreenName(screenName: String) {
        UAirship.shared().analytics.trackScreen(screenName)
    }

    fun checkForDeepLink(deepLink: String) {
        val screenName = deepLink
        var idForModule = ""

        if (screenName.contains("slug", true)) {
            val splitArr = deepLink.split("slug=")
            if (splitArr.isNotEmpty()) {
                idForModule = splitArr[splitArr.size - 1]
            }
        }

        deepLinkStr = deepLink

        if (screenName.contains("craft", true)) {
            if (isUserLoggedIn()) {
                if (screenName.contains("ready_to_pour", true)) {
                    activity?.let { ac ->
                        if (ac is HomeActivity) {
                            ac.viewPager.setCurrentItem(0, false)
                            ac.setTab(1)
                        }
                    }
                }
            }
        } else if (screenName.contains("recipe", true) && screenName.contains("slug", true)) {
            val recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromSlug(idForModule)
            recipeModel?.let { rModel ->
                val intent = Intent(this, RecipeActivity::class.java)
                intent.putExtra("recipeId", rModel.id)
                startActivity(intent)
            }
        } else if (screenName.contains("explore", true)) {
            if (screenName.contains("barsys_mixlist", true)) {
                val intent = Intent(context, AllMixListActivity::class.java)
                intent.putExtra(Constants.isFromStarterKit, false)
                startActivity(intent)
            } else if (screenName.contains("starter_kit", true)) {
                val intent = Intent(context, AllMixListActivity::class.java)
                intent.putExtra(Constants.isFromStarterKit, true)
                startActivity(intent)
            } else if (screenName.contains("crowd_favorite", true)) {
                val intent = Intent(this, CrowdFavoritesListActivity::class.java)
                startActivity(intent)
            } else if (screenName.contains("explore_cocktails", true)) {
                val intent = Intent(this, MedyoOptionListActivity::class.java)
                startActivity(intent)
            } else if (screenName.contains("cocktails", true)) {
                val intent = Intent(this, MedyoRecipeActivity::class.java)
                intent.putExtra("title", "Cocktails")
                intent.putExtra("position", 0)
                startActivity(intent)
            } else if (screenName.contains("popular_cocktails", true)) {
                val intent = Intent(this, MedyoRecipeActivity::class.java)
                intent.putExtra("title", "Popular Cocktails")
                intent.putExtra("position", 1)
                startActivity(intent)
            } else if (screenName.contains("cocktail_of_the_week", true)) {
                val intent = Intent(this, MedyoRecipeActivity::class.java)
                intent.putExtra("title", "Cocktail Of The Week")
                intent.putExtra("position", 2)
                startActivity(intent)
            } else if (screenName.contains("coaster_2", true)) {
                val phoneNumber = Config.getPrefString(Constants.phoneNumber) ?: ""
                val url =   if (phoneNumber.startsWith("+91")) {
                    "https://barsys.com/in/product/coaster-20"

                    Log.d("PhoneCheck", "Starts with +91")
                } else {
                    "https://barsys.com/us/product/coaster-20"
                    Log.d("PhoneCheck", "Other country code")
                }
                val intent = Intent(this, TermsConditionsScreen::class.java)
                intent.putExtra("url", url)
                intent.putExtra("terms", "Coaster 2.0")
                startActivity(intent)
            } else if (screenName.contains("barsys_360", true)||screenName.contains("barsys360", true)) {
                val phoneNumber = Config.getPrefString(Constants.phoneNumber) ?: ""
                val url =   if (phoneNumber.startsWith("+91")) {
                  "https://barsys.com/in/product/barsys-360"

                    Log.d("PhoneCheck", "Starts with +91")
                } else {
                    "https://barsys.com/us/product/barsys-360"
                    Log.d("PhoneCheck", "Other country code")
                }

                val intent = Intent(this, TermsConditionsScreen::class.java)
                intent.putExtra("url", url)
                intent.putExtra("terms", "Barsys 360")
                startActivity(intent)
            } else if (screenName.contains("barsys_2", true)) {
                val phoneNumber = Config.getPrefString(Constants.phoneNumber) ?: ""
                val url =   if (phoneNumber.startsWith("+91")) {
                    "https://barsys.com/in/product/barsys-20"

                    Log.d("PhoneCheck", "Starts with +91")
                } else {
                    "https://barsys.com/us/product/barsys-20"
                    Log.d("PhoneCheck", "Other country code")
                }
                val intent = Intent(this, TermsConditionsScreen::class.java)
                intent.putExtra("url", url)
                intent.putExtra("terms", "Barsys 2.0 +")
                startActivity(intent)
            } else if (screenName.contains("explore_cocktails/popular_blogs", true)) {
                if (idForModule == "") {
                    val intent = Intent(context, BlogListActivity::class.java)
                    intent.putExtra("isFromMedyoData", true)
                    startActivity(intent)
                } else {
                    val blogId = AppDatabase.getDatabase(this)?.blogsDao()?.getBySlug(idForModule)
                    val intent = Intent(this, BlogDetailsActivity::class.java)
                    intent.putExtra("blogPostId", blogId)
                    startActivity(intent)
                }
            } else if (screenName.contains("explore_cocktails/blogs", true)) {
                if (idForModule == "") {
                    val intent = Intent(context, BlogListActivity::class.java)
                    intent.putExtra("isFromMedyoData", true)
                    startActivity(intent)
                } else {
                    val blogId = AppDatabase.getDatabase(this)?.blogsDao()?.getBySlug(idForModule)
                    val intent = Intent(this, BlogDetailsActivity::class.java)
                    intent.putExtra("blogPostId", blogId)
                    startActivity(intent)
                }
            } else if (screenName.contains("blog", true)) {
                if (idForModule == "") {
                    val intent = Intent(context, BlogListActivity::class.java)
                    startActivity(intent)
                } else {
                    val blogId = AppDatabase.getDatabase(this)?.blogsDao()?.getBySlug(idForModule)
                    val intent = Intent(this, BlogDetailsActivity::class.java)
                    intent.putExtra("blogPostId", blogId)
                    startActivity(intent)
                }
            } else if (screenName.contains("mixlist", true)) {
                val apiService: BarsysInterfaces =
                    ApiClient.client?.create(BarsysInterfaces::class.java)!!
                val call = apiService.allGetServiceCall(
                    "getPlaylistsBySlug?slug=$idForModule", "BarsysWebAPP"
                )

                val executor = Executors.newSingleThreadExecutor()
                executor.execute {
                    val response = call.execute()
                    val playListsTable = response.body()?.let { PlayListsTable.getPlayList(it) }
                    runOnUiThread {
                        // Update UI with the result
                        playListsTable?.let { playTable ->
                            val intent = Intent(this, MixListDetailsActivity::class.java)
                            intent.putExtra("playListId", playTable.playListId)
                            intent.putExtra("isFromMyMixList", false)
                            startActivity(intent)
                        }
                    }
                }
            } else {
                activity?.let { ac ->
                    if (ac is HomeActivity) {
                        ac.viewPager.setCurrentItem(2, false)
                        ac.setTab(3)
                    }
                }
            }
        } else if (screenName.contains("bars_and_brands", true)) {
            if (idForModule == "") {
                val intent = Intent(this, BarsListActivity::class.java)
                startActivity(intent)
            } else {
                val crowdFavorite = AppDatabase.getDatabase(this)?.barsDao()?.getByName(idForModule)
                val intent = Intent(this, BarsActivity::class.java)
                intent.putExtra("bars", crowdFavorite)
                startActivity(intent)
            }
        } else if (screenName.contains("mixologist", true)) {
            if (idForModule == "") {
                val intent = Intent(this, BarsAndMixologistsListActivity::class.java)
                startActivity(intent)
            } else {
                val mixologist =
                    AppDatabase.getDatabase(this)?.mixologistsDao()?.getFromSlug(idForModule)
                val intent = Intent(this, MixologistActivity::class.java)
                intent.putExtra("mixologist", mixologist)
                startActivity(intent)
            }
        } else if (screenName.contains("units", true)) {
            val intent = Intent(this, PreferenceActivity::class.java)
            startActivity(intent)
        } else if (screenName.contains("product", true)) {
            if (idForModule.contains("coaster_2", true)) {
                val phoneNumber = Config.getPrefString(Constants.phoneNumber) ?: ""
                val url =   if (phoneNumber.startsWith("+91")) {
                    "https://barsys.com/in/product/coaster-20"

                    Log.d("PhoneCheck", "Starts with +91")
                } else {
                    "https://barsys.com/us/product/coaster-20"
                    Log.d("PhoneCheck", "Other country code")
                }

                val intent = Intent(this, TermsConditionsScreen::class.java)
                intent.putExtra("url", url)
                intent.putExtra("terms", "Coaster 2.0")
                startActivity(intent)
            } else if (idForModule.contains("barsys_360", true)|| idForModule.contains("barsys360", true)) {
                val phoneNumber = Config.getPrefString(Constants.phoneNumber) ?: ""
                val url =   if (phoneNumber.startsWith("+91")) {
                    "https://barsys.com/in/product/barsys-360"

                    Log.d("PhoneCheck", "Starts with +91")
                } else {
                    "https://barsys.com/us/product/barsys-360"
                    Log.d("PhoneCheck", "Other country code")
                }

                val intent = Intent(this, TermsConditionsScreen::class.java)
                intent.putExtra("url", url)
                intent.putExtra("terms", "Barsys 360")
                startActivity(intent)
            } else if (idForModule.contains("barsys_2", true)) {
                val phoneNumber = Config.getPrefString(Constants.phoneNumber) ?: ""
                val url =   if (phoneNumber.startsWith("+91")) {
                    "https://barsys.com/in/product/barsys-20"

                    Log.d("PhoneCheck", "Starts with +91")
                } else {
                    "https://barsys.com/us/product/barsys-20"
                    Log.d("PhoneCheck", "Other country code")
                }
                val intent = Intent(this, TermsConditionsScreen::class.java)
                intent.putExtra("url", url)
                intent.putExtra("terms", "Barsys 2.0 +")
                startActivity(intent)
            } else {
                activity?.let { ac ->
                    if (ac is HomeActivity) {
                        ac.viewPager.setCurrentItem(2, false)
                        ac.setTab(3)
                    }
                }
            }
        } else if (screenName.contains("search", true)) {
            if (screenName.contains("recipe", true)) {
                activity?.let { ac ->
                    if (ac is HomeActivity) {
                        ac.viewPager.setCurrentItem(3, false)
                        ac.setTab(4)
                    }
                }
            } else if (screenName.contains("mixlist", true)) {
                activity?.let { ac ->
                    if (ac is HomeActivity) {
                        ac.viewPager.setCurrentItem(3, false)
                        ac.setTab(4)
                    }
                }
            } else {
                activity?.let { ac ->
                    if (ac is HomeActivity) {
                        ac.viewPager.setCurrentItem(3, false)
                        ac.setTab(4)
                    }
                }
            }
        } else if (screenName.contains("menu", true)) {
            if (isUserLoggedIn()) {
                if (screenName.contains("profile", true)) {
                    val intent = Intent(this, YourInfoActivity::class.java)
                    startActivity(intent)
                } else if (screenName.contains("favorites", true)) {
                    val intent = Intent(this, MyFavoritesActivity::class.java)
                    startActivity(intent)
                } else if (screenName.contains("my_drinks", true)) {
                    val intent = Intent(this, MyDrinksActivity::class.java)
                    startActivity(intent)
                } else if (screenName.contains("my_mixlist", true)) {
                    val intent = Intent(this, AllMixListActivity::class.java)
                    startActivity(intent)
                } else if (screenName.contains("preferences", true)) {
                    val intent = Intent(this, PreferenceActivity::class.java)
                    startActivity(intent)
                } else if (screenName.contains("app_guide", true)) {
                    /*val intent = FlutterActivity
                        .withNewEngine()
                        .initialRoute("device_onboarding_all")
                        .build(this)
                    startActivity(intent)*/
                } else {
                    activity?.let { ac ->
                        if (ac is HomeActivity) {
                            ac.callDrawerMethod()
                        }
                    }
                }
            }
        } else if (screenName.contains("page", true)) {
            if (screenName.contains("faq", false)) {
                val intent = Intent(
                    this,
                    TermsConditionsScreen::class.java
                )
                intent.putExtra("url", "https://barsys.com/faqs")
                intent.putExtra("terms", "FAQs")
                startActivity(intent)
            } else if (screenName.contains("contact_us", true)) {
                val intent = Intent(
                    this,
                    TermsConditionsScreen::class.java
                )
                intent.putExtra("url", "https://barsys.com/contact-us")
                intent.putExtra("terms", "Contact Us")
                startActivity(intent)
            } else if (screenName.contains("privacy_policy", true)) {
                val intent = Intent(
                    this,
                    TermsConditionsScreen::class.java
                )
                intent.putExtra("url", "https://barsys.com/privacy-policy")
                intent.putExtra("terms", "Privacy Policy")
                startActivity(intent)
            } else if (screenName.contains("terms_of_service", true)) {
                val intent = Intent(
                    this,
                    TermsConditionsScreen::class.java
                )
                intent.putExtra("url", "https://barsys.com/terms-of-service")
                intent.putExtra("terms", "Terms of Service")
                startActivity(intent)
            }
        } else if (screenName.contains("about_us", true)) {
            val intent = Intent(
                this,
                TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/our-story")
            intent.putExtra("terms", "About Us")
            startActivity(intent)
        } else if (screenName.contains("control_center", true)) {
            if (isUserLoggedIn()) {
                if (isConnectedToDevice()) {
                    if (screenName.contains("my_bar", false)) {
                        activity?.let { ac ->
                            if (ac is HomeActivity) {
                                ac.viewPager.setCurrentItem(0, false)
                                ac.setTab(1)
                            }
                        }
                    } else if (screenName.contains("station", true)) {
                        startActivity(Intent(this, StationActivity::class.java))
                    } else if (screenName.contains("flush", true)) {
                        val intent = Intent(this, StationSelectionActivity::class.java)
                        intent.putExtra("isFromStationCleanUp", false)
                        startActivity(intent)
                    } else if (screenName.contains("clean", true)) {
                        val intent = Intent(this, StationSelectionActivity::class.java)
                        intent.putExtra("isFromStationCleanUp", true)
                        startActivity(intent)
                    } else {
                        activity?.let { ac ->
                            if (ac is HomeActivity) {
                                ac.viewPager.setCurrentItem(4, false)
                                ac.setTab(5)
                            }
                        }
                    }
                }
            }
        } else if (screenName.contains("custom", true)) {
            if (isUserLoggedIn()) {
                activity?.let { ac ->
                    if (ac is HomeActivity) {
                        ac.viewPager.setCurrentItem(1, false)
                        ac.setTab(2)
                    }
                }
            }
        } else if (screenName.contains("available_device", true)) {
            if (isUserLoggedIn()) {
                if (isConnectedToDevice()) {
                    activity?.let { ac ->
                        if (ac is HomeActivity) {
                            ac.viewPager.setCurrentItem(4, false)
                            ac.setTab(5)
                        }
                    }
                }
            }
        } else if (screenName.contains("device_selection", true)) {
            if (isUserLoggedIn()) {
                if (isConnectedToDevice()) {
                    activity?.let { act ->
                        if (act is HomeActivity) {
                            act.clickOnBluetooth()
                        }
                    }
                }
            }
        }
    }

    private fun isUserLoggedIn(): Boolean {
        if (!Commons.isSuccessLogin(this)) {
            Commons.showLoginAskingDialog(this)
            isFromDeepLinks = true
            return false
        } else {
            if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                isFromDeepLinks = true
                return false
            }
        }
        isFromDeepLinks = false
        return true
    }

    private fun isConnectedToDevice(): Boolean {
        if (mBindedService != null && mBindedService!!.btConnect) {
            isFromDeepLinks = false
            return true
        } else {
            activity?.let { act ->
                if (act is HomeActivity) {
                    act.openDeviceConnectPopup()
                }
            }
        }
        isFromDeepLinks = true
        return false
    }

    fun assignChannelTagUser(tag: String) {
        UAirship.shared().channel.editTags()
            .addTag(tag)
            .apply()
    }

    fun assignChannelTagGroup(tag: String) {
        UAirship.shared().channel.editTagGroups()
            .addTag("has360Machine", tag)
            .apply()
    }

    fun assignChannelSetTagGroup(category: Array<String>) {
        UAirship.shared().channel.editTagGroups()
            .setTags("preferences", category.toSet())
            .apply()
    }

    fun assignChannelRemoveTagUser(tag: String) {
        UAirship.shared().channel.editTags()
            .removeTag(tag)
            .apply()
    }

    fun assignChannelRemoveTagGroup(tag: String) {
        UAirship.shared().channel.editTagGroups()
            .removeTag("has360Machine", tag)
            .apply()
    }

    private val handler = Handler(Looper.getMainLooper())
    private val checkInterval = 60_000L // 1 minute

    private val checkRunnable = object : Runnable {
        override fun run() {
            checkUserStatus(this@BaseActivity)
            handler.postDelayed(this, checkInterval)
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(checkRunnable) // start periodic check
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(checkRunnable) // stop when activity not visible
    }
    // 🔹 User Status Check API Call
    open fun checkUserStatus(context: Context) {
        val phoneNumber = getPrefString(phoneNumber)
        if (phoneNumber.isNullOrEmpty()) {
            return
        }

        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/loginv1?phone_number=$phoneNumber")

        call.enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                Log.e("UserCheck==> ", "${response.body()}")
                if (response.isSuccessful) {
                    try {
                        val json = response.body()?.asJsonObject
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }else{
                    showAccountDeletedDialogAndLogout()
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                Log.e("UserCheck", "Failed: ${t.message}")
            }
        })
    }
    fun showAccountDeletedDialogAndLogout() {
        if (isFinishing || isDestroyed) return

        val dialog = Dialog(this@BaseActivity, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_account_deleted)

        val messageText = dialog.findViewById<TextView>(R.id.messageText)
        val logoutBT = dialog.findViewById<TextView>(R.id.logoutBT)
        messageText.text = "Account not found"
        logoutBT.setOnClickListener {
            dialog.dismiss()
            logout()
        }
        dialog.show()
    }

    private fun linkunlikCall(context: Context?, likeUnlikeModel: LikeUnlikeModel, tag: String?){
        val phoneNumber = getPrefString(phoneNumber)
        if (phoneNumber.isNullOrEmpty()) {
            return
        }

        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/loginv1?phone_number=$phoneNumber")

        call.enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                Log.e("UserCheck==> ", "${response.body()}")
                if (response.isSuccessful) {
                    try {
                        if (likeUnlikeModel.isLike == 0) {
                            if (likeUnlikeModel.fkCuratedRecipeDisp == 0) {
                                AppDatabase.getDatabase(context!!)!!.favRecipeDao()
                                    .deleteCustom(likeUnlikeModel.fkCustomRecipeDisp)
                            } else {
                                AppDatabase.getDatabase(context!!)!!.favRecipeDao()
                                    .delete(likeUnlikeModel.fkCuratedRecipeDisp)
                            }
                        } else {
                            val userFavoritesModel = UserFavoritesModel()
                            userFavoritesModel.fkUserId = getPrefInt(userId)
                            userFavoritesModel.fkCuratedRecipeDisp = likeUnlikeModel.fkCuratedRecipeDisp
                            userFavoritesModel.fkCustomRecipeDisp = likeUnlikeModel.fkCustomRecipeDisp
                            userFavoritesModel.isLike = likeUnlikeModel.isLike
                            userFavoritesModel.ismixologist = 0
                            var u1: UserFavoritesModel? = null
                            u1 = if (userFavoritesModel.fkCuratedRecipeDisp == 0) {
                                AppDatabase.getDatabase(context!!)!!.favRecipeDao()
                                    .getByIdCustom(userFavoritesModel.fkCustomRecipeDisp)
                            } else {
                                AppDatabase.getDatabase(context!!)!!.favRecipeDao()
                                    .getById(userFavoritesModel.fkCuratedRecipeDisp)
                            }
                            if (u1 != null) {
                                return
                            }
                            AppDatabase.getDatabase(context)!!.favRecipeDao().insert(userFavoritesModel)
                        }
                        if (likeUnlikeModel.fkCuratedRecipeDisp == 0) {
                            AppDatabase.getDatabase(context)!!.userRecipeDao()
                                .update(likeUnlikeModel.fkCustomRecipeDisp, likeUnlikeModel.isLike)
                        } else {
                            AppDatabase.getDatabase(context)!!.recipeDao()!!
                                .update(likeUnlikeModel.fkCuratedRecipeDisp, likeUnlikeModel.isLike)
                        }
                        val accessToken = getPrefString(authToken)
                        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
                        val call = apiService.serviceCall(
                            "user/recipe/like", likeUnlikeModel, accessToken!!
                        )
                        callService(call, tag!!, context)
                        statsEventApiCall(
                            likeUnlikeModel.fkCuratedRecipeDisp, likeUnlikeModel.fkCustomRecipeDisp, 1
                        )
                        val json = response.body()?.asJsonObject
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }else{
                    showAccountDeletedDialogAndLogout()
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                Log.e("UserCheck", "Failed: ${t.message}")
            }
        })


    }
}