package com.app.barsys.utils

import android.content.Context
import androidx.core.content.edit
import com.app.barsys.utils.AppPreferences.Companion.PREFERENCE_NAME

class SessionHelper(context: Context) {

    companion object {
        private const val KEY_LOGIN_TIME = "login_time"
        private const val NINETY_DAYS_MS = 90L * 24 * 60 * 60 * 1000
    }

    private val prefs = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE)

    fun markLogin() {
        prefs.edit { putLong(KEY_LOGIN_TIME, System.currentTimeMillis()) }
    }

    fun isExpired(): Boolean {
        val loginTime = prefs.getLong(KEY_LOGIN_TIME, 0L)
        return loginTime == 0L || System.currentTimeMillis() - loginTime > NINETY_DAYS_MS
    }


}
