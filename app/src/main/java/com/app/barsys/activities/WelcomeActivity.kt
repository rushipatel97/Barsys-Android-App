package com.app.barsys.activities


import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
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
    private lateinit var existingUserTv: TextView
    private lateinit var newUserTv: TextView
    private lateinit var downloadingTv: TextView
    private lateinit var nextTv: TextView
    private lateinit var migrationInfoLayout: LinearLayout
    private lateinit var migrationOptionLayout: LinearLayout
    private lateinit var migrationOptionMainLayout: RelativeLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_screen_layout)
        init()
        progressBar = findViewById(R.id.progressBar)
        progressBar.progress = 0
        BarsysApplication.whichDeviceSelect = -1

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            BluetoothService.mBindedService!!.disconnectble(this)
        }
        handler.postDelayed(runnable, delayMillis)
    }

    private fun init() {
        existingUserTv = findViewById(R.id.existingUserTv)
        newUserTv = findViewById(R.id.newUserTv)
        migrationInfoLayout = findViewById(R.id.migrationInfoLayout)
        migrationOptionLayout = findViewById(R.id.migrationOptionLayout)
        nextTv = findViewById(R.id.nextTv)
        downloadingTv = findViewById(R.id.downloadingTv)
        migrationOptionMainLayout = findViewById(R.id.migrationOptionMainLayout)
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
                Log.e("token", "run: " + getPrefString(authToken))

                if (getPrefString(authToken) != "" && codeVerified) {
                    if (checkAllDataUpdated()) {
                        val intent = Intent(this@WelcomeActivity, HomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        showUserMigrationOption()

                        /*val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
                        intent.putExtra("isFromLogin", true)
                        startActivity(intent)
                        finish()*/
                    }

                } else {
                    showUserMigrationOption()

                    /*val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
                    intent.putExtra("isFromLogin", true)
                    startActivity(intent)
                    finish()*/
                }
            }
        }
    }

    private fun showUserMigrationOption() {
        migrationOptionMainLayout.visibility = View.VISIBLE
        migrationOptionLayout.visibility = View.VISIBLE
        downloadingTv.visibility = View.GONE
        progressBar.visibility = View.GONE

        existingUserTv.setOnClickListener {
            migrationOptionLayout.visibility = View.GONE
            migrationInfoLayout.visibility = View.VISIBLE
        }
        nextTv.setOnClickListener {
            val intent = Intent(this@WelcomeActivity, LoginActivityNew::class.java)
            startActivity(intent)
            Handler().postDelayed(Runnable {
                migrationOptionLayout.visibility = View.VISIBLE
                migrationInfoLayout.visibility = View.GONE
            }, 100)

            //finish()
        }
        newUserTv.setOnClickListener {
            val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
            intent.putExtra("isFromLogin", true)
            startActivity(intent)
            //finish()
        }

    }

    private fun checkAllDataUpdated(): Boolean {
        val dateOfBirth = Config.getPrefLong(Constants.userDob)
        val userName = Config.getPrefString(Constants.userName)
        val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
        val preferenceTwo = Config.getPrefBoolean(Constants.preferenceTwo)

        if (dateOfBirth == 0L) {
            return false
        } else if (userName!!.isEmpty()) {
            return false
        } else if (!preferenceOne) {
            return false
        } else if (!preferenceTwo) {
            return false
        }
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
    }
}