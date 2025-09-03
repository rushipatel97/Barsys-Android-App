/*
 * MIT License
 *
 *    Copyright (c) 2021 Felix Biego
 *
 *    Permission is hereby granted, free of charge, to any person obtaining a copy
 *    of this software and associated documentation files (the "Software"), to deal
 *    in the Software without restriction, including without limitation the rights
 *    to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *    copies of the Software, and to permit persons to whom the Software is
 *    furnished to do so, subject to the following conditions:
 *
 *    The above copyright notice and this permission notice shall be included in all
 *    copies or substantial portions of the Software.
 *
 *    THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *    IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *    FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *    AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *    LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *    OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *    SOFTWARE.
 */

package com.app.barsys.otamodule.app

import android.annotation.TargetApi
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.application.BarsysApplication.Companion.bleManager
import com.app.barsys.application.BarsysApplication.Companion.isSendMessage
import com.app.barsys.application.BarsysApplication.Companion.message
import com.app.barsys.application.BarsysApplication.Companion.showNotif
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.BLservice
import com.app.barsys.otamodule.ble.LEManager
import com.app.barsys.otamodule.ble.LeManagerCallbacks
import com.app.barsys.services.BluetoothService
import no.nordicsemi.android.ble.BleManager
import no.nordicsemi.android.ble.BuildConfig
import no.nordicsemi.android.ble.data.Data
import java.io.File
import java.io.IOException


/**
 *
 */
class ForegroundService : Service(), DataListener {

    companion object {

        const val SERVICE_ID = 9052
        const val SERVICE_ID2 = 9053
        const val NOTIFICATION_CHANNEL = BuildConfig.APPLICATION_ID
        const val VESPA_DEVICE_ADDRESS = "00:00:00:00:00:00" // <--- YOUR MAC address here

        var deviceName = ""
        var bat = 0
        var notify = 0

        var serviceRunning = false

        var connected = false
        var prt = 0
        var parts = 0
        var fastMode = false
    }

    private var startID = 0
    private lateinit var context: Context
    private var isReconnect = false
    val PREF_KEY_REMOTE_MAC_ADDRESS = "pref_remote_mac_address"
    var mtu = 500

    /**
     * Called by the system when the service is first created.  Do not call this method directly.
     */
    override fun onCreate() {
        super.onCreate()

        isReconnect = false
        context = this

        notificationChannel(false, this)

        bleManager = LEManager(this)
        (bleManager as LEManager).setGattCallbacks(bleManagerCallback)
        (bleManager as LEManager).connect(BLservice.deviceFinal).enqueue()
        // (bleManager as LEManager).disconnect()

        DataReceiver.bindListener(this)

        if (isSendMessage) {
            val byteArray = message
            sendData(byteArray.toByteArray())
        } else {
            if (BluetoothService.mBindedService!!.activity != null) {
                ((BluetoothService.mBindedService!!.activity) as BaseActivity).startUplaod()
            }
        }
    }

    fun sendData(data: ByteArray): Boolean {
        return if (bleManager != null) {
            (bleManager as LEManager).writeBytes(fastMode, data)
        } else {
            false
        }
    }

    private fun transmitData(data: ByteArray, progress: Int, context: Context): Boolean {
        return if (bleManager != null) {
            (bleManager as LEManager).transmitData(
                fastMode,
                data,
                progress,
                context,
                this@ForegroundService::onProgress
            )
        } else {
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onDestroy() {

        serviceRunning = false
        connected = false
        isReconnect = false

        startID = 0

        bleManager?.close()

        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancelAll()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationMgr =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationMgr.deleteNotificationChannel(NOTIFICATION_CHANNEL)
        }

        super.onDestroy()
    }

    private fun cancelNotification(notifyId: Int, context: Context) {
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(
            notifyId
        )
    }


    @RequiresApi(Build.VERSION_CODES.P)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null || this.startID != 0) {
            Log.d("-------", "Running")
        } else {
            this.startID = startId

            if (intent.hasExtra("origin")) {
                Log.d("-------", "Service started on device boot")
            } else {
                val notification = notify(getString(R.string.scan), false, SERVICE_ID)
                startForeground(SERVICE_ID, notification)

                connected = false
                ConnectionReceiver().notifyStatus(false)
            }
        }
        serviceRunning = true

        return START_STICKY
    }


    fun notify(text: String, priority: Boolean, id: Int): Notification {
        val intent = Intent(context, HomeActivity::class.java)
        val pendingIntent =
            PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val notBuild = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL)
        notBuild.setSmallIcon(R.drawable.logo_app)
        notBuild.color = ContextCompat.getColor(this, R.color.purple_500)
        notBuild.setContentIntent(pendingIntent)
        //notBuild.setContentTitle(contentText)
        notBuild.setContentText(text)
        if (priority) {
            notBuild.priority = NotificationCompat.PRIORITY_HIGH
            //notBuild.setSound(Uri.parse("android.resource://${BuildConfig.APPLICATION_ID}/"+R.raw.notification))
            notBuild.setShowWhen(true)
        } else {
            notBuild.priority = priority(prt)
            notBuild.setSound(Uri.EMPTY)
            notBuild.setShowWhen(false)
        }
        notBuild.setOnlyAlertOnce(true)
        val notification = notBuild.build()
        notificationChannel(priority, context).notify(id, notification)
        return notification
    }

    @TargetApi(Build.VERSION_CODES.O)
    private fun notificationChannel(priority: Boolean, context: Context): NotificationManager {
        val notificationMgr =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val notificationChannel: NotificationChannel
            if (priority) {
                notificationChannel = NotificationChannel(
                    NOTIFICATION_CHANNEL,
                    BuildConfig.APPLICATION_ID,
                    NotificationManager.IMPORTANCE_HIGH
                )
                notificationChannel.description = context.getString(R.string.channel_desc)
                notificationChannel.lightColor = ContextCompat.getColor(context, R.color.purple_700)
                notificationChannel.enableLights(true)
                notificationChannel.enableVibration(true)
            } else {
                notificationChannel = NotificationChannel(
                    NOTIFICATION_CHANNEL,
                    BuildConfig.APPLICATION_ID,
                    NotificationManager.IMPORTANCE_MIN
                )
                notificationChannel.description = context.getString(R.string.channel_desc)
                notificationChannel.lightColor = ContextCompat.getColor(context, R.color.purple_700)
                notificationChannel.enableLights(false)
                notificationChannel.enableVibration(false)
            }
            notificationMgr.createNotificationChannel(notificationChannel)
        }
        return notificationMgr

    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private val bleManagerCallback: LeManagerCallbacks = object : LeManagerCallbacks() {

        @RequiresApi(Build.VERSION_CODES.P)
        override fun onDeviceConnected(device: BluetoothDevice) {
            super.onDeviceConnected(device)
            ConnectionReceiver().notifyStatus(true)
        }

        override fun onDeviceReady(device: BluetoothDevice) {
            super.onDeviceReady(device)
            connected = true

            if (isSendMessage) {
                val byteArray = message
                sendData(byteArray.toByteArray())
            }
        }

        /**
         * Called when the Android device started connecting to given device.
         * The [.onDeviceConnected] will be called when the device is connected,
         * or [.onError] in case of error.
         * @param device the device that got connected
         */
        override fun onDeviceConnecting(device: BluetoothDevice) {
            super.onDeviceConnecting(device)
            connected = false
        }

        /**
         * Called when user initialized disconnection.
         * @param device the device that gets disconnecting
         */
        override fun onDeviceDisconnecting(device: BluetoothDevice) {
            super.onDeviceDisconnecting(device)
            connected = false
            ConnectionReceiver().notifyStatus(false)
        }

        /**
         * Called when the device has disconnected (when the callback returned
         * [BluetoothGattCallback.onConnectionStateChange()] with state DISCONNECTED),
         * but ONLY if the [BleManager.shouldAutoConnect] method returned false for this device when it was connecting.
         * Otherwise the [.onLinkLossOccur] method will be called instead.
         * @param device the device that got disconnected
         */
        @RequiresApi(Build.VERSION_CODES.P)
        override fun onDeviceDisconnected(device: BluetoothDevice) {
            super.onDeviceDisconnected(device)
            connected = false
            ConnectionReceiver().notifyStatus(false)
        }

        /**
         * This callback is invoked when the Ble Manager lost connection to a device that has been connected
         * with autoConnect option (see [BleManager.shouldAutoConnect].
         * Otherwise a [.onDeviceDisconnected] method will be called on such event.
         * @param device the device that got disconnected due to a link loss
         */
        @RequiresApi(Build.VERSION_CODES.P)
        override fun onLinkLossOccurred(device: BluetoothDevice) {
            super.onLinkLossOccurred(device)
            connected = false
            ConnectionReceiver().notifyStatus(false)
        }


        override fun onError(device: BluetoothDevice, message: String, errorCode: Int) {
            super.onError(device, message, errorCode)
            connected = false

            stopSelf(startID)
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onDataReceived(data: Data) {

        if (data.getByte(0) == (0xF1).toByte()) {
            val next = ((data.getByte(1)!!.toPInt()) * 256) + (data.getByte(2)!!.toPInt())
            sendData(context, next)
        }
        if (data.getByte(0) == (0xAA).toByte()) {
            fastMode = data.getByte(1) == (0x01).toByte()
            // Toast.makeText(context, "Fastmode: $fastMode", Toast.LENGTH_SHORT).show()
            if (fastMode) {
                uploadData(context)
            } else {
                sendData(context, 0)
            }
        }
        if (data.getByte(0) == (0xF2).toByte()) {
            // Toast.makeText(context, "Transfer Complete", Toast.LENGTH_SHORT).show()
            ProgressReceiver().getProgress(100, "Transfer Complete")
            Handler().postDelayed({
                cancelNotification(SERVICE_ID2, context)
            }, 2000)
        }
        if (data.getByte(0) == (0x0F).toByte()) {
            val textArray = ByteArray(data.size() - 1)
            for (x in 1 until data.size()) {
                textArray[x - 1] = data.getByte(x)!!
            }
            ProgressReceiver().getProgress(101, String(textArray))
        }

        //Complete update code
        if (data.getByte(0) == (0xFA).toByte()) {
            val ver =
                String.format("v%01d.%02d", data.getByte(1)!!.toPInt(), data.getByte(2)!!.toPInt())
            //textView.text = "${FG.deviceName}\t$ver"
        }

        val rawValues: ByteArray = data.value!!
        val message: String = convert(rawValues).replace("([\\r\\n\\t])".toRegex(), "")

        val reponsebuilder = StringBuilder()
        for (value in rawValues) {
            reponsebuilder.append(Integer.toHexString(value.toString().toInt())).append(", ")
        }

        /* if (BluetoothService.mBindedService.activity is MakeDrinkActivity){
             (BluetoothService.mBindedService.activity as MakeDrinkActivity).setReadData(message);
         }else if(BluetoothService.mBindedService.activity is BaseActivity){
             (BluetoothService.mBindedService.activity as BaseActivity).logMessage(message);
         }*/
    }

    private fun convert(data: ByteArray): String {
        val sb = java.lang.StringBuilder(data.size)
        for (datum in data) {
            if (datum > 0) sb.append(Char(datum.toUShort()))
        }
        return sb.toString()
    }

    fun uploadData(context: Context) {
        var current = 0
        val thread = Thread {
            while (current < parts) {
                sendData(context, current)
                current++
            }
        }
        thread.start()
    }

    private fun onProgress(progress: Int, context: Context) {
        var txt = context.getString(R.string.send_data)
        if (showNotif) {
            if (progress == 100) {
                txt = context.getString(R.string.transfer_complete)
            }
        } else {
            cancelNotification(SERVICE_ID2, context)
        }
        ProgressReceiver().getProgress(progress, txt)
    }


    @Throws(IOException::class)
    fun sendData(context: Context, pos: Int) {
        val dir = File(context.cacheDir, "data")
        val data = File(dir, "data$pos.bin").readBytes()
        val s = mtu
        val total = data.size / s

        for (x in 0 until total) {
            val arr = ByteArray(s + 2)
            arr[0] = (0xFB).toByte()
            arr[1] = x.toByte()
            for (y in 0 until s) {
                arr[y + 2] = data[(x * s) + y]
            }
            sendData(arr)
        }

        if (data.size % s != 0) {
            val arr = ByteArray((data.size % s) + 2)
            arr[0] = (0xFB).toByte()
            arr[1] = total.toByte()
            for (y in 0 until data.size % s) {
                arr[y + 2] = data[(total * s) + y]
            }
            sendData(arr)
        }

        val update = byteArrayOfInts(0xFC, data.size / 256, data.size % 256, pos / 256, pos % 256)
        val cur = ((pos.toFloat() / parts) * 100).toInt()
        transmitData(update, cur, context)
    }
}