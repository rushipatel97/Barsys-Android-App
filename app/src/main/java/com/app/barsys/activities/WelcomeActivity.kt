package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R

class WelcomeActivity : AppCompatActivity() {

    private lateinit var nextTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /*window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )*/
        setContentView(R.layout.welcome_screen_layout)
        nextTv = findViewById(R.id.nextTv)

        nextTv.setOnClickListener {
            val intent = Intent(this, DOBActivity::class.java)
            startActivity(intent)
        }
    }
}