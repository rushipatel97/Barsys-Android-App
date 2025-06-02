package com.app.barsys.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Binder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.app.barsys.BuildConfig
import com.app.barsys.R
import com.app.barsys.activities.BarsActivity
import com.app.barsys.activities.BlogDetailsActivity
import com.app.barsys.activities.CrowdFavoritesListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MedyoRecipeActivity
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.activities.MixologistActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.activities.SaveDrinkActivity
import com.app.barsys.application.BarsysApplication.Companion.bleManager
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.baseclass.BaseActivity.Companion.activity
import com.app.barsys.bluetooth.BLservice
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MyProgressDialog

class BluetoothService : Service() {
    private var myReceiver: MyReceiver? = null
    private var mBinder: IBinder = LocalBinder()
    private var NOTIFICATION_CHANNEL = BuildConfig.APPLICATION_ID
    private var serviceRunning = false
    private var connected = false

    inner class LocalBinder : Binder() {

        val serverInstance: BluetoothService
            get() = this@BluetoothService
    }

    override fun onBind(intent: Intent): IBinder {
        return mBinder
    }

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter()
        filter.addAction("barsys.coaster.connected")
        filter.addAction("barsys.coaster.disconnected")
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
        filter.addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
        myReceiver = MyReceiver()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(myReceiver, filter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(myReceiver, filter)
        }
    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        initData()
        return START_REDELIVER_INTENT
    }

    private fun initData() {
        if (activity != null) {
            /*Toast.makeText(
                activity,
                "Searching for Barsys Coaster",
                Toast.LENGTH_SHORT
            ).show()*/

            when (activity) {
                is HomeActivity -> {
                    (activity as HomeActivity).openDialog2(HashMap())
                }

                is RecipeActivity -> {
                    (activity as RecipeActivity).openDialog2(HashMap())
                }

                is MixDetailsActivity -> {
                    (activity as MixDetailsActivity).openDialog2(HashMap())
                }

                is BarsActivity -> {
                    (activity as BarsActivity).openDialog2(HashMap())
                }

                is CrowdFavoritesListActivity -> {
                    (activity as CrowdFavoritesListActivity).openDialog2(HashMap())
                }

                is MixologistActivity -> {
                    (activity as MixologistActivity).openDialog2(HashMap())
                }

                is MedyoRecipeActivity -> {
                    (activity as MedyoRecipeActivity).openDialog2(HashMap())
                }

                is MyFavoritesActivity -> {
                    (activity as MyFavoritesActivity).openDialog2(HashMap())
                }
            }

            if (bleManager != null) {
                bleManager!!.disconnect().enqueue()
            }
            var title = "Searching for coaster"
            var subTitle = "Once connected to coaster, craft your favorite recipes!!!"
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                title = "Searching for Barsys360"
                subTitle = "Once connected to Barsys360, craft your favorite recipes!!!"
            }
            val NOTIFICATION_CHANNEL_ID = "BarsysCoaster"
            val builder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
                .setOngoing(false)
                .setContentTitle(title)
                .setContentText(subTitle)
                .setSmallIcon(R.drawable.logo_app)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val notificationManager =
                    getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                val notificationChannel = NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    NOTIFICATION_CHANNEL_ID,
                    NotificationManager.IMPORTANCE_LOW
                )
                notificationChannel.description = NOTIFICATION_CHANNEL_ID
                notificationChannel.setSound(null, null)
                notificationManager.createNotificationChannel(notificationChannel)
                startForeground(2, builder.build())
            }
            startScanDeviceProcess()
        }
    }

    private fun startScanDeviceProcess() {
        if (mBindedService != null) {
            /* mBindedService!!.myProgressDialog =
                 MyProgressDialog.show(activity, "", "")*/
            Handler(Looper.getMainLooper()).postDelayed({
                val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                mBindedService!!.scanLeDeviceNew(
                    true,
                    bluetoothAdapter,
                    activity,
                    7000
                )
            }, 1000)
        } else {
            mBindedService = BLservice()
            mBindedService!!.btConnect = false
            mBindedService!!.activity = activity
            mBindedService!!.isCancellDrink = false
            mBindedService!!.myProgressDialog =
                MyProgressDialog.show(activity!!, "", "")
            Handler(Looper.getMainLooper()).postDelayed({
                val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                mBindedService!!.scanLeDeviceNew(
                    true, bluetoothAdapter, activity,  /*1, null,*/
                    7000
                )
            }, 1000)
        }
    }

    private fun stopUpdates() {
        unregisterReceiver(myReceiver)
    }

    override fun onDestroy() {
        serviceRunning = false
        connected = false
        if (bleManager != null) {
            bleManager!!.close()
        }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancelAll()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationMgr = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationMgr.deleteNotificationChannel(NOTIFICATION_CHANNEL)
        }
        super.onDestroy()
        stopUpdates()
    }

    inner class MyReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (action != null && action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                if (state == BluetoothAdapter.STATE_OFF) {
                    if (mBindedService != null) {
                        mBindedService!!.btConnect = false
                        mBindedService!!.disconnectble(activity)
                    }
                    try {
                        if (bleManager != null) {
                            bleManager!!.disconnect().enqueue()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    stopForeground(true)
                }
            } else if (action != null && action.equals(
                    "barsys.coaster.disconnected",
                    ignoreCase = true
                )
            ) {
                if (mBindedService != null) {
                    mBindedService!!.btConnect = false
                }
                try {
                    if (bleManager != null) {
                        bleManager!!.disconnect().enqueue()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                stopForeground(true)
            } else {
                val NOTIFICATION_CHANNEL_ID = "BarsysCoaster"
                val stopService = Intent(context, MyReceiver2::class.java)
                stopService.setAction("barsys.coaster.self.disconnected")
                val snoozePendingIntent = PendingIntent.getBroadcast(
                    context,
                    1,
                    stopService,
                    PendingIntent.FLAG_IMMUTABLE
                )
                var title = "Coaster Connected"
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    title = "Barsys360 Connected"
                }
                val builder = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
                    .setOngoing(false)
                    .setContentTitle(title)
                    .setContentText("Open the application to craft your favorite recipes!!!")
                    .setSmallIcon(R.drawable.logo_app)
                    .addAction(R.drawable.bluetoothnew, "DISCONNECT COASTER", snoozePendingIntent)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val notificationManager =
                        getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                    val notificationChannel = NotificationChannel(
                        NOTIFICATION_CHANNEL_ID,
                        NOTIFICATION_CHANNEL_ID,
                        NotificationManager.IMPORTANCE_LOW
                    )
                    notificationChannel.description = NOTIFICATION_CHANNEL_ID
                    notificationChannel.setSound(null, null)
                    notificationManager.createNotificationChannel(notificationChannel)
                    startForeground(1, builder.build())
                }
            }
        }
    }

    class MyReceiver2 : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (action != null && action.equals(
                    "barsys.coaster.self.disconnected",
                    ignoreCase = true
                )
            ) {
                if (mBindedService != null) {
                    mBindedService!!.btConnect = false
                    mBindedService!!.disconnectble(activity)
                }
                context.stopService(Intent(context, BluetoothService::class.java))
            }
        }
    }

    companion object {
        var mBindedService: BLservice? = null
    }
}