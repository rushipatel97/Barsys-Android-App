package com.app.barsys.utils

import android.content.Context
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.edit
import com.app.barsys.BuildConfig
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.eventmapping.AnalyticsRequest
import com.app.barsys.eventmapping.DeviceEvent
import com.app.barsys.eventmapping.PropertiesEvent
import com.app.barsys.eventmapping.SessionEvent
import com.app.barsys.eventmapping.SourceEvent
import com.app.barsys.eventmapping.UsersEvent
import com.app.barsys.models.EventsResponseModel
import com.app.barsys.rest.ApiClientEventMapping
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Constants.authToken
import com.app.barsys.utils.Constants.deviceNameConect
import com.app.barsys.utils.Constants.deviceTypeConect
import com.app.barsys.utils.Constants.parentEvent
import com.app.barsys.utils.Constants.userSessionId
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

object EventMappingHelper {
    private var sessionId: String? = null

    fun sendAnalyticsEvent(
        context: Context,
        eventName: String,
        recipeSource: String,
        propertiesEvent: PropertiesEvent,
        debug: Boolean = BuildConfig.DEBUG,
        parentEventId: String? = null,
        legacyEventId: String? = null
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val propertiesMap = mutableMapOf<String, Any?>()
            propertiesMap["full_name"] = propertiesEvent.fullName
            propertiesMap["email"] = propertiesEvent.email
            propertiesMap["date_of_birth"] = propertiesEvent.dateOfBirth
            propertiesEvent.phoneNumber?.let {  propertiesMap["phone_number"] = it.replace("%2B","+")}
            propertiesMap["recipe_id"] = propertiesEvent.recipeId
            propertiesMap["recipe_name"] = propertiesEvent.recipeName
            propertiesMap["recipe_img"] = propertiesEvent.recipeImg
            propertiesMap["ingredients"] = propertiesEvent.ingredients
            propertiesMap["mixlist_id"] = propertiesEvent.mixlistId
            propertiesMap["mixlist_name"] = propertiesEvent.mixlistName
            propertiesMap["mixlist_img"] = propertiesEvent.mixlistImg
            propertiesMap["recipe"] = propertiesEvent.recipe
            propertiesMap["volume_ml"] = propertiesEvent.volumeMl
            propertiesMap["poured_ingredients"] = propertiesEvent.pouredIngredients
            propertiesMap["unpoured_ingredients"] = propertiesEvent.unpouredIngredients

            val filteredMap = propertiesMap.filterValues { it != null }

            val request = AnalyticsRequest(
                debug = debug,
                device = getDeviceEvent(),
                event = eventName,
                legacyEventId = legacyEventId,
                parentEventId = parentEventId,
                properties = filteredMap,
                recipe_source = recipeSource, //previously "Barsys"
                schemaVersion = "barsys.event-v1",
                session = getSessionEvent(context),
                source = getSourceEvent(),
                timestamp = getCurrentIsoTimestamp(),
                user = getUserEvent(context),
            )
            val accessToken = if (!getPrefString(authToken).equals("")) {
                getPrefString(authToken)
            } else {
                "secret"  // for before log login events
            }
            Log.e("TAG", "sendAnalyticsEvent: $accessToken")
            Log.e("TAG", "sendAnalyticsEvent: " + Gson().toJson(request))
            ApiClientEventMapping.api.sendAnalyticsEvent("Bearer $accessToken", request)
                .enqueue(object : Callback<EventsResponseModel> {
                    override fun onResponse(
                        call: Call<EventsResponseModel>,
                        response: Response<EventsResponseModel>
                    ) {
                        val json = Gson().toJson(response.body())
                        val jsonObj = JSONObject(json)
                        val eventId = jsonObj.getString("event_id")
                        parentEvent = eventId
                        Log.d("EVENT_ID", eventId)
                        Log.d(
                            "sendAnalyticsEvent",
                            " sendAnalyticsEvent Success Events: " + Gson().toJson(response.body())
                        )
                    }

                    override fun onFailure(call: Call<EventsResponseModel>, t: Throwable) {
                        Log.e("API", "Error: ${t.message}")
                    }
                })
        }
    }

    private fun getCurrentIsoTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }
    private fun getDeviceEvent(): DeviceEvent {
        var deviceId = "nil"
        var deviceType = "nil"
        runCatching {
            if (deviceTypeConect != null && deviceNameConect != null) {
                deviceId =deviceNameConect
                deviceType = deviceTypeConect
            }
        }

        return DeviceEvent(
            deviceId = deviceId,
            deviceType = deviceType
        )
    }
    private fun getSourceEvent(): SourceEvent {
        return SourceEvent(
            product = "android_app",
            version = BuildConfig.VERSION_NAME,
            environment = if (BuildConfig.DEBUG) "development" else "production"
        )
    }
    private fun getUserEvent(context: Context): UsersEvent {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

        val userID = getPrefInt(Constants.userId).toString().let {
            if (it == "0") "" else it
        }
        val accountId = prefs.getString("account_id", "unknown_account") ?: "unknown_account"
        val anonymousId = prefs.getString("anonymous_id", null) ?: run {
            val newId = "a-${UUID.randomUUID()}"
            prefs.edit { putString("anonymous_id", newId) }
            newId
        }
        val finalID = if (anonymousId.isNullOrEmpty()){
            getDeviceId(context = context)
        } else {
            anonymousId
        }
        val localeTag = Locale.getDefault().toLanguageTag()
        val locale = if (Locale.getDefault().country.equals("IN", ignoreCase = true)) {
            "en-IN"
        } else {
            localeTag
        }
        return UsersEvent(
            userId = userID,
            anonymousId = finalID,
            locale = locale,
            timezone = TimeZone.getDefault().id,
            timezoneOffset = getTimezoneOffset()
        )
    }
    private fun getSessionEvent(context: Context): SessionEvent {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        val dateTimeUTCFormat = dateFormat.format(Date())
        val uniqueId = getPrefInt(userSessionId)
        val sessionId = getSessionId() //"Barsys_${uniqueId}_$dateTimeUTCFormat"
        val userAgent = "null" //"Barsys/${BuildConfig.VERSION_NAME} (Android; ${Build.VERSION.RELEASE})"
        return SessionEvent(
            sessionId = sessionId,
            ip = getPublicIp(),
            network = getNetworkType(context),
            mobileType = if (isTablet(context)) "Tablet" else "Phone",//Build.BRAND,
            mobileModel = Build.MODEL,
            mobileOs = "Android",
            mobileOsVersion = Build.VERSION.RELEASE
        )
    }

    fun getTimezoneOffset(): String {
        val tz = TimeZone.getDefault()
        val offsetInMillis = tz.rawOffset
        val hours = offsetInMillis / 3600000
        val minutes = Math.abs((offsetInMillis / 60000) % 60)
        return String.format("%+03d:%02d", hours, minutes)
    }
    private fun getPublicIp(): String {
        return try {
            val client = okhttp3.OkHttpClient()
            val request = okhttp3.Request.Builder()
                .url("https://api.ipify.org?format=json")
                .build()

            val response = client.newCall(request).execute()
            val json = response.body?.string()
            val ip = org.json.JSONObject(json ?: "{}").optString("ip", "0.0.0.0")
            response.close()
            ip
        } catch (e: Exception) {
            e.printStackTrace()
            "0.0.0.0"
        }
    }
    private fun getNetworkType(context: Context): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return "unknown"
        val capabilities = cm.getNetworkCapabilities(network) ?: return "unknown"

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            else -> "Unknown"
        }
    }
    fun getUnit(number: String): String = when (number) {
        "0" -> "Piece(s)"
        "1" -> "Pinch(s)"
        "2" -> "Teaspoons(s)"
        "3" -> "Strip(s)"
        "4" -> "Drop(s)"
        "5" -> "Dash(s)"
        "6" -> "Splash(es)"
        "7" -> "Barspoon(s)"
        "8" -> "Scoop(s)"
        "9" -> "Inch(es)"
        "10" -> "OZ"
        "11" -> "ML"
        "12" -> "Cup(s)"
        else -> ""
    }
    fun isTablet(context: Context): Boolean {
        return (context.resources.configuration.screenLayout
                and Configuration.SCREENLAYOUT_SIZE_MASK) >= Configuration.SCREENLAYOUT_SIZE_LARGE
    }

    fun getSessionId(): String {
        // If sessionId already exists, return the same one
        if (sessionId != null) {
            return sessionId!!
        }
        // Otherwise, generate a new one at app start
        val dateFormat =
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
        val dateTimeUTCFormat = dateFormat.format(Date())

        val uniqueId = getPrefInt(userSessionId)
        sessionId = "Barsys_${uniqueId}_$dateTimeUTCFormat"

        return sessionId!!
    }
    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }
}