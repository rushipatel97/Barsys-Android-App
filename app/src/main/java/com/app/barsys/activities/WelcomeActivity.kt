package com.app.barsys.activities


import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.authToken

class WelcomeActivity : AppCompatActivity() {

    lateinit var progressBar: ProgressBar
    private val handler = Handler(Looper.getMainLooper())
    private val delayMillis: Long = 100
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_screen_layout)
        progressBar = findViewById(R.id.progressBar)
        progressBar.progress = 0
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
                    val intent = Intent(this@WelcomeActivity, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }else {
                    val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
                    intent.putExtra("isFromLogin", true)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
    }
}