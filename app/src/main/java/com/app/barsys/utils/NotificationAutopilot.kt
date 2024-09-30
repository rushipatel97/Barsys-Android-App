package com.app.barsys.utils

import android.content.Context
import androidx.core.content.ContextCompat
import com.app.barsys.R
import com.urbanairship.AirshipConfigOptions
import com.urbanairship.Autopilot
import com.urbanairship.UAirship
import com.urbanairship.push.notifications.NotificationProvider


class NotificationAutopilot : Autopilot() {
    override fun createAirshipConfigOptions(context: Context): AirshipConfigOptions? {
        val builder = AirshipConfigOptions.newBuilder()

        // Set default credentials. Alternatively you can set production and development separately
        builder
            //.setDevelopmentAppKey(context.resources.getString(R.string.airship_app_staging_key))
            .setAppKey(context.resources.getString(R.string.airship_app_production_key))
            //.setDevelopmentAppSecret(context.resources.getString(R.string.airship_secret_staging_key))
            .setAppSecret(context.resources.getString(R.string.airship_secret_production_key))
            .setProductionAppSecret(context.resources.getString(R.string.airship_secret_production_key))
            .setProductionAppKey(context.resources.getString(R.string.airship_app_production_key))
            .setChannelCaptureEnabled(true)
           // .applyDefaultProperties(context)

        // Set site. Either SITE_US or SITE_EU
        builder.setSite(AirshipConfigOptions.SITE_US)

        // Set Common Notification config
        builder.setNotificationAccentColor(ContextCompat.getColor(context, R.color.black))
            .setNotificationIcon(R.drawable.icon_black)
            .setNotificationChannel(NotificationProvider.DEFAULT_NOTIFICATION_CHANNEL)

        // Allowlists. Use * to allow anything
        // builder.setUrlAllowList(arrayOf("*"))

        // Other config
        return builder.build()
    }

    override fun onAirshipReady(airship: UAirship) {
        airship.pushManager.userNotificationsEnabled = false
    }

}