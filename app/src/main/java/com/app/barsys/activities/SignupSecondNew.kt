package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.UserModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.SignUpApiCall
import com.app.barsys.utils.EditTextBackEvent
import com.google.gson.JsonElement

class SignupSecondNew : BaseActivity(), ResponseInterface {

    private lateinit var nextTv: TextView
    private lateinit var passwordEditText: AppCompatEditText
    private lateinit var confirmPasswordEditText: AppCompatEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup_second_new)

        val backImageView: ImageView = findViewById(R.id.back_btn)
        nextTv = findViewById(R.id.nextTv)
        passwordEditText = findViewById(R.id.passwordEditText)
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText)

        backImageView.setOnClickListener { finish() }

        nextTv.setOnClickListener {
            if (Constants.performListener()) {
                return@setOnClickListener
            }
            val passwordEditTextStr = passwordEditText.text.toString()
            val confirmPasswordEditTextStr = confirmPasswordEditText.text.toString()

            if (passwordEditTextStr.isEmpty()) {
                Commons.showMessage(this, "Please enter password")
                return@setOnClickListener
            }

            if (confirmPasswordEditTextStr.isEmpty()) {
                Commons.showMessage(this, "Please enter confirm password")
                return@setOnClickListener
            }

            if (confirmPasswordEditTextStr != passwordEditTextStr) {
                Commons.showMessage(this, "Passwords do not match")
                return@setOnClickListener
            }
            if (confirmPasswordEditTextStr.length < 6 || passwordEditTextStr.length < 6) {
                Commons.showMessage(this, "The passwords must be at least 6 characters.")
                return@setOnClickListener
            }

            val userModel = intent.getParcelableExtra<UserModel>("userModel")
            userModel?.password = passwordEditTextStr

            signUpApiCall(this, userModel!!, SignUpApiCall)
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(SignUpApiCall, ignoreCase = true)) {
            parseLoginSignup(jsonElement)
        }
    }
}