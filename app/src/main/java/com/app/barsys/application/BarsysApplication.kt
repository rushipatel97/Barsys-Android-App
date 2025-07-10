package com.app.barsys.application

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.otamodule.ble.LeManagerCallbacks
import com.app.barsys.utils.AppPreferences
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.NotificationAutopilot
import com.appsflyer.AppsFlyerLib
import com.bumptech.glide.Glide
import com.google.firebase.FirebaseApp
import com.kochava.tracker.Tracker
import com.urbanairship.UAirship
import no.nordicsemi.android.ble.BleManager

class BarsysApplication : Application(), Application.ActivityLifecycleCallbacks {
    companion object {
        @JvmField
        var isSendMessage: Boolean = false

        @JvmField
        var isFromDeepLinks: Boolean = false

        @JvmField
        var deepLinkStr: String = ""

        @JvmField
        var message: String = ""

        @JvmField
        var makeId: Int = 0

        @JvmField
        var hashMap: HashMap<String, BLEdevice> = HashMap()

        @JvmField
        var isSearchWorking: Boolean = false

        @JvmField
        var isSearchDialogCancel: Boolean = false

        @JvmField
        var bleManager: BleManager<LeManagerCallbacks>? = null

        @JvmField
        var showNotif: Boolean = false

        @JvmField
        var drinkStarted: Boolean = false

        @JvmField
        var whichDeviceSelect: Int = -1

        var appContext: Context? = null
            private set
    }

    private val afDevKey = "zBmx3FGzR8AyA3g4vFY5SV"

    @get:Synchronized
    var instance: BarsysApplication? = null
        private set

    private var foregroundCount = 0
    private var sessionStart = 0L

    override fun onCreate() {
        super.onCreate()
        instance = this
        appContext = applicationContext
        registerActivityLifecycleCallbacks(this)

        isSendMessage = false
        AppPreferences.instance.init()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        FirebaseApp.initializeApp(this)
        UAirship.takeOff(this)
        NotificationAutopilot().createAirshipConfigOptions(this)
        Tracker.getInstance().startWithAppGuid(applicationContext, "kobarsys-android-d6x7")
        //Tracker.getInstance().setIntelligentConsentGranted(false)
        // FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG);

        AppsFlyerLib.getInstance().init(afDevKey, null, this)
        AppsFlyerLib.getInstance().setDebugLog(true) // optional
        // Delay start until you set customerUserId:
        AppsFlyerLib.getInstance().waitForCustomerUserId(true)
        // You can delay start if you need to wait for login
        AppsFlyerLib.getInstance().start(this)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        Glide.get(this).clearMemory()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        Glide.get(this).trimMemory(level)
    }

    override fun onActivityStarted(activity: Activity) {
        if (foregroundCount++ == 0) {
            // App returning to foreground
            sessionStart = System.currentTimeMillis()
            println("App foregrounded $sessionStart")
        }
    }

    override fun onActivityStopped(activity: Activity) {
        if (--foregroundCount == 0) {
            // App fully went to background
            val sessionEnd = System.currentTimeMillis()
            val sessionDuration = sessionEnd - sessionStart
            setTimeSpentEvent(sessionStart, sessionEnd)
            logSession(sessionDuration)
        }
    }

    private fun logSession(durationMs: Long) {
        println("Session duration: ${durationMs}ms")
    }

    // Unused lifecycle methods:
    override fun onActivityCreated(activity: Activity, bundle: Bundle?) {
        setupEdgeToEdge(activity)
    }

    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, bundle: Bundle) = Unit

    @SuppressLint("HardwareIds")
    private fun setTimeSpentEvent(sessionStart: Long, sessionEnd: Long) {
        if (Config.getPrefInt(Constants.userId).toString() == "0") {
            val androidId = Settings.Secure.getString(
                appContext!!.contentResolver,
                Settings.Secure.ANDROID_ID
            )
            val eventValues = mapOf(
                "user_id" to androidId,
                "session_start_time" to sessionStart,
                "session_end_time" to sessionEnd
            )

            AppsFlyerLib.getInstance().logEvent(appContext, "time_spent_on_app", eventValues)
        } else {
            val eventValues = mapOf(
                "user_id" to Config.getPrefInt(Constants.userId).toString(),
                "session_start_time" to sessionStart,
                "session_end_time" to sessionEnd
            )

            AppsFlyerLib.getInstance().logEvent(appContext, "time_spent_on_app", eventValues)
        }
    }

    private fun setupEdgeToEdge(activity: Activity) {
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)
        val root = activity.findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }
}