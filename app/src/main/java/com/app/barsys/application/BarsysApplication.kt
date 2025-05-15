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
        @kotlin.jvm.JvmField
        var isSendMessage: Boolean = false

        @kotlin.jvm.JvmField
        var isFromDeepLinks: Boolean = false

        @kotlin.jvm.JvmField
        var deepLinkStr: String = ""

        @kotlin.jvm.JvmField
        var message: String = ""

        @kotlin.jvm.JvmField
        var makeId: Int = 0

        @kotlin.jvm.JvmField
        var hashMap: HashMap<String, BLEdevice> = HashMap()

        @kotlin.jvm.JvmField
        var isSearchWorking: Boolean = false

        @kotlin.jvm.JvmField
        var isSearchDialogCancel: Boolean = false

        @kotlin.jvm.JvmField
        var bleManager: BleManager<LeManagerCallbacks>? = null

        @kotlin.jvm.JvmField
        var showNotif: Boolean = false

        @kotlin.jvm.JvmField
        var drinkStarted: Boolean = false

        @kotlin.jvm.JvmField
        var whichDeviceSelect: Int = -1

        var appContext: Context? = null
            private set
    }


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