package com.app.barsys.application

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.app.barsys.utils.AppPreferences
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.authToken
import com.bumptech.glide.Glide

class BarsysApplication : Application() {
    //public static HashMap<String, BLEdevice> hashMap = new HashMap<>();
    companion object {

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