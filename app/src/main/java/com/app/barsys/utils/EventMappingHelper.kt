package com.app.barsys.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.app.barsys.BuildConfig
import com.app.barsys.eventmapping.AnalyticsRequest
import com.app.barsys.eventmapping.DeviceEvent
import com.app.barsys.eventmapping.PropertiesEvent
import com.app.barsys.eventmapping.SessionEvent
import com.app.barsys.eventmapping.SourceEvent
import com.app.barsys.eventmapping.UserEvent
import com.app.barsys.rest.ApiClientEventMapping
import com.google.gson.JsonElement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.content.edit
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Constants.authToken
import retrofit2.Call
import retrofit2.Callback

object EventMappingHelper {
    fun sendAnalyticsEvent(
        context: Context,
        eventName: String,
        properties: PropertiesEvent,
        debug: Boolean = false,
        parentEventId: String? = null
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val request = AnalyticsRequest(
                schemaVersion = "barsys.event-v1",
                event = eventName,
                timestamp = getCurrentIsoTimestamp(),
                source = getSourceEvent(),
                user = getUserEvent(context),
                session = getSessionEvent(context),
                device = getDeviceEvent(context),
                properties = properties,
                debug = debug,
                parentEventId = parentEventId
            )
            val accessToken = getPrefString(authToken)

             ApiClientEventMapping.api.sendAnalyticsEvent(accessToken!!,request)
                    .enqueue(object : Callback<JsonElement> {
                        override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                            Log.d("API", "Response: ${response.body()}")
                        }

                        override fun onFailure(call: Call<JsonElement>, t: Throwable) {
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

    private fun getSourceEvent(): SourceEvent {
        return SourceEvent(
            product = "android_app",
            version = BuildConfig.VERSION_NAME,
            environment = if (BuildConfig.DEBUG) "staging" else "production"
        )
    }

    private fun getUserEvent(context: Context): UserEvent {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

        val userId = prefs.getString("user_id", "unknown_user") ?: "unknown_user"
        val accountId = prefs.getString("account_id", "unknown_account") ?: "unknown_account"
        val anonymousId = prefs.getString("anonymous_id", null) ?: run {
            val newId = "a-${UUID.randomUUID()}"
            prefs.edit { putString("anonymous_id", newId) }
            newId
        }

        return UserEvent(
            userId = userId,
            anonymousId = anonymousId,
            accountId = accountId,
            locale = Locale.getDefault().toLanguageTag(),
            timezone = TimeZone.getDefault().id
        )
    }


    private fun getDeviceEvent(context: Context): DeviceEvent {
        val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        return DeviceEvent(
            deviceId = deviceId,
            deviceType = "${Build.MANUFACTURER}_${Build.MODEL}",
            os = "android",
            osVersion = Build.VERSION.RELEASE ?: "unknown"
        )
    }
    private fun getSessionEvent(context: Context): SessionEvent {
        val sessionId = "s-${UUID.randomUUID()}"
        val userAgent = "Barsys/${BuildConfig.VERSION_NAME} (Android; ${Build.VERSION.RELEASE})"

        return SessionEvent(
            sessionId = sessionId,
            ip = getPublicIp(),
            userAgent = userAgent,
            network = getNetworkType(context)
        )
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
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "mobile"
            else -> "unknown"
        }
    }
}


