package com.app.barsys.application

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.utils.AppPreferences
import com.bumptech.glide.Glide
import com.app.barsys.otamodule.ble.LeManagerCallbacks
import com.app.barsys.utils.Constants
import com.app.barsys.utils.NotificationAutopilot
import com.appsflyer.AppsFlyerLib
import com.google.firebase.FirebaseApp
import com.kochava.tracker.Tracker
import com.urbanairship.UAirship
import no.nordicsemi.android.ble.BleManager
import java.util.UUID

class BarsysApplication : Application() {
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


    override fun onCreate() {
        super.onCreate()
        instance = this
        appContext = applicationContext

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
}