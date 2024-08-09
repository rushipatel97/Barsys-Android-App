package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.google.gson.JsonElement

class ForgotPasswordView : BaseActivity(), ResponseInterface {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password_view)
        val textViewDesc: TextView = findViewById(R.id.textViewDesc)
        val resendButton: AppCompatButton = findViewById(R.id.resendButton)

        val phone = intent.getBooleanExtra("phone", false)
        val fkUserId = intent.getIntExtra("fkUserId", 0)

        if (phone) {
            textViewDesc.text = "Reset code\nsent to your\nsms."
        }

        resendButton.setOnClickListener {
            val text = intent.getStringExtra("text")
            if (phone) {
                forgotPasswordphone(this, text ?: "", "forgotPasswordPhone")
            } else {
                forgotPassword(this, text ?: "", "forgotPassword")
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            if (!isDestroyed) {
                val intent = Intent(this, ConfirmCodeActivity::class.java).apply {
                    putExtra("fkUserId", fkUserId)
                    putExtra("isFromUserMigrationLogin", false)
                    putExtra("isForgotPassword", true)
                    putExtra("isPhone", phone)
                }
                startActivity(intent)
                finish()
            }
        }, 5000)
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        showToast(resources.getString(R.string.str_resent_successfully))
    }
}