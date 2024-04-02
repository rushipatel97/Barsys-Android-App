package com.app.barsys.application

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.utils.AppPreferences
import com.bumptech.glide.Glide
import com.app.barsys.otamodule.ble.LeManagerCallbacks
import no.nordicsemi.android.ble.BleManager

class BarsysApplication : Application() {
    companion object {
        @kotlin.jvm.JvmField
        var isSendMessage: Boolean = false

        @kotlin.jvm.JvmField
         var message: String = ""

        @kotlin.jvm.JvmField
         var hashMap: HashMap<String, BLEdevice> = HashMap()

        @kotlin.jvm.JvmField
        var bleManager: BleManager<LeManagerCallbacks>? = null

        @kotlin.jvm.JvmField
        var showNotif: Boolean = false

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