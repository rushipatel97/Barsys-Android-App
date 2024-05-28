package com.app.barsys.activities


import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Config.Companion.setPrefString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.authToken

class WelcomeActivity : BaseActivity() {

    lateinit var progressBar: ProgressBar
    private val handler = Handler(Looper.getMainLooper())
    private val delayMillis: Long = 100
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_screen_layout)
        progressBar = findViewById(R.id.progressBar)
        progressBar.progress = 0

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            BluetoothService.mBindedService!!.disconnectble(this)
            BarsysApplication.whichDeviceSelect = -1
        }
        handler.postDelayed(runnable, delayMillis)
    }

    private val runnable = object : Runnable {
        override fun run() {
            handler.postDelayed(this, delayMillis)
            var progress = progressBar.progress
            progress += 10
            progressBar.progress = progress
            if (progress == 100) {
                handler.removeCallbacks(this)

                val codeVerified = Config.getPrefBoolean(Constants.codeVerified)

                if (getPrefString(authToken) != "" && codeVerified) {
                    if (checkAllDataUpdated()) {
                        val intent = Intent(this@WelcomeActivity, HomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
                        intent.putExtra("isFromLogin", true)
                        startActivity(intent)
                        finish()
                    }

                } else {
                    val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
                    intent.putExtra("isFromLogin", true)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }

    private fun checkAllDataUpdated(): Boolean {
        val dateOfBirth = Config.getPrefLong(Constants.userDob)
        val userName = Config.getPrefString(Constants.userName)
        val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
        val preferenceTwo = Config.getPrefBoolean(Constants.preferenceTwo)
        val preferenceThree = Config.getPrefBoolean(Constants.preferenceThree)

        if (dateOfBirth == 0L) {
            return false
        } else if (userName!!.isEmpty()) {
            return false
        } else if (!preferenceOne) {
            return false
        } else if (!preferenceTwo) {
            return false
        } /*else if (!preferenceThree) {
            return false
        }*/
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
    }
}