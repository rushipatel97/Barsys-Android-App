package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R

class SignupActivity : AppCompatActivity() {
    lateinit var signIn_tv: TextView
    lateinit var email_signup_tv: TextView
    lateinit var mobile_number_signup_tv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /*window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )*/
        setContentView(R.layout.activity_signup)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        backImageView.setOnClickListener { v: View? -> finish() }
        signIn_tv = findViewById(R.id.signIn_tv)
        email_signup_tv = findViewById(R.id.email_signup_tv)
        mobile_number_signup_tv = findViewById(R.id.mobile_number_signup_tv)
        signIn_tv.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
        email_signup_tv.setOnClickListener {
            val intent = Intent(this, EnterNameActivity::class.java)
            intent.putExtra("isForEmail", true)
            startActivity(intent)
        }
        mobile_number_signup_tv.setOnClickListener {
            val intent = Intent(this, EnterNameActivity::class.java)
            intent.putExtra("isForEmail", false)
            startActivity(intent)
        }
    }
}