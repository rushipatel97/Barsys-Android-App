package com.app.barsys.utils

import android.content.SharedPreferences
import com.app.barsys.application.BarsysApplication

class AppPreferences private constructor() {
    var pref: SharedPreferences? = null
        get() {
            if (field == null) {
                val PRIVATE_MODE = 0
                field = BarsysApplication.appContext!!
                    .getSharedPreferences(PREFERENCE_NAME, PRIVATE_MODE)
            }
            return field
        }
        private set
    var editor: SharedPreferences.Editor? = null
        get() {
            if (field == null) {
                field = pref!!.edit()
            }
            return field
        }
        private set

    fun init() {
        val isFirstTime = isFirstTime
        if (isFirstTime) {
            //Config.setPrefString(Constants.authToken, "cd79522d2987cd3d562ac2ded3a3806d")
            this.isFirstTime = false
        }
    }

    private var isFirstTime: Boolean
        private get() {
            var value = true
            if (pref != null && pref!!.contains(IS_FIRST_TIME)) {
                value = pref!!.getBoolean(IS_FIRST_TIME, true)
            }
            return value
        }
        private set(value) {
            editor!!.putBoolean(IS_FIRST_TIME, value)
            editor
        }

    companion object {
        private const val PREFERENCE_NAME = "barsys"
        private const val IS_FIRST_TIME = "isFirstTime"

        @JvmField
        val instance = AppPreferences()
    }
}
