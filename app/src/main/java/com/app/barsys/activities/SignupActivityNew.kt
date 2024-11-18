package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.appcompat.widget.AppCompatEditText
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.UserModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Constants

class SignupActivityNew : BaseActivity() {

    private lateinit var nextTv: TextView
    private lateinit var emailEditText: AppCompatEditText
    private lateinit var termsOfServiceCb: AppCompatCheckBox
    private lateinit var privacyPolicyCb: AppCompatCheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup_new)

        val backImageView: ImageView = findViewById(R.id.back_btn)
        nextTv = findViewById(R.id.next_tv)
        emailEditText = findViewById(R.id.emailEditText)
        termsOfServiceCb = findViewById(R.id.termsOfServiceCb)
        privacyPolicyCb = findViewById(R.id.privacyPolicyCb)
        val termsOfUseTextView = findViewById<TextView>(R.id.termsOfUseTextView)
        val privacyPolicyTv = findViewById<TextView>(R.id.privacyPolicyTv)

        backImageView.setOnClickListener { finish() }

        termsOfUseTextView.setOnClickListener {
            val intent = Intent(
                this,
                TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://thebarsys.com/terms-of-service.html")
            intent.putExtra("terms", "Terms of Service")
            startActivity(intent)
        }

        privacyPolicyTv.setOnClickListener {
            val intent = Intent(
                this,
                TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://thebarsys.com/privacy-policy.html")
            intent.putExtra("terms", "Privacy Policy")
            startActivity(intent)
        }

        nextTv.setOnClickListener {
            if (Constants.performListener()) {
                return@setOnClickListener
            }
            val phoneString = emailEditText.text.toString()

            if (phoneString.isEmpty()) {
                Commons.showMessage(this, "Please enter email Address")
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(phoneString).matches()) {
                Commons.showMessage(this, resources.getString(R.string.error_valid_email))
                return@setOnClickListener
            }

            if (!termsOfServiceCb.isChecked) {
                Commons.showMessage(
                    this,
                    resources.getString(R.string.str_please_select_terms_of_service)
                )
                return@setOnClickListener
            }

            if (!privacyPolicyCb.isChecked) {
                Commons.showMessage(this, "Please Privacy Policy")
                return@setOnClickListener
            }


            val userModel = intent.getParcelableExtra<UserModel>("userModel")
            userModel?.username = phoneString
            userModel?.email = phoneString

            val intent = Intent(this, SignupSecondNew::class.java)
            intent.putExtra("isFromLogin", false)
            intent.putExtra("userModel", userModel)
            startActivity(intent)
            //finish()
        }
    }
}