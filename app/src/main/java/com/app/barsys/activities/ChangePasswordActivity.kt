package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.utils.Config.Companion.hideKeyboard
import com.app.barsys.utils.Constants.enterConfirmPassword
import com.app.barsys.utils.Constants.enterPassword
import com.app.barsys.utils.Constants.passwordsDonotMatch
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EditTextImeBackListener
import com.google.gson.JsonElement

class ChangePasswordActivity : BaseActivity(), ResponseInterface, EditTextImeBackListener {
    private var isToggle = false
    private var isToggle2 = false
    private lateinit var invalidTextView: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)
        val isPhone = intent.getBooleanExtra("isPhone", false)

        val continueButton = findViewById<AppCompatButton>(R.id.continueButton)

        val passwordEditText = findViewById<EditTextBackEvent>(R.id.edittext3)
        val confirmPasswordEditText = findViewById<EditTextBackEvent>(R.id.edittext4)
        val passwordToggleImageView = findViewById<AppCompatImageView>(R.id.passwordToggleImageView)
        val relativeLayout = findViewById<ScrollView>(R.id.relativeLayout)
        invalidTextView = findViewById(R.id.invalidTextView)

        passwordEditText.setOnEditTextImeBackListener(this)
        confirmPasswordEditText.setOnEditTextImeBackListener(this)

        passwordToggleImageView.setOnClickListener {
            if (!isToggle) {
                isToggle = true
                passwordToggleImageView.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.passwordon,
                        null
                    )
                )
                passwordEditText.transformationMethod = null
                passwordEditText.setSelection(passwordEditText.text!!.length)
            } else {
                isToggle = false
                passwordToggleImageView.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.closeeye,
                        null
                    )
                )
                passwordEditText.transformationMethod = PasswordTransformationMethod()
                passwordEditText.setSelection(passwordEditText.text!!.length)
            }
        }

        val confirmPasswordToggleImageView =
            findViewById<AppCompatImageView>(R.id.confirmpasswordToggleImageView)

        confirmPasswordToggleImageView.setOnClickListener {
            if (!isToggle2) {
                isToggle2 = true
                passwordToggleImageView.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.passwordon,
                        null
                    )
                )
                confirmPasswordEditText.transformationMethod = null
                confirmPasswordEditText.setSelection(confirmPasswordEditText.text!!.length)
            } else {
                isToggle2 = false
                passwordToggleImageView.setImageDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.closeeye,
                        null
                    )
                )
                confirmPasswordEditText.transformationMethod = PasswordTransformationMethod()
                confirmPasswordEditText.setSelection(confirmPasswordEditText.text!!.length)
            }
        }

        continueButton.setOnClickListener {
            hideKeyboard(this)

            val view = currentFocus
            view?.clearFocus()

            val passwordString = passwordEditText.text.toString().trim()
            val confirmPasswordString = confirmPasswordEditText.text.toString().trim()

            when {
                passwordString.isEmpty() -> {
                    invalidTextView.text = enterPassword
                    invalidTextView.visibility = View.VISIBLE
                    return@setOnClickListener
                }

                confirmPasswordString.isEmpty() -> {
                    invalidTextView.text = enterConfirmPassword
                    invalidTextView.visibility = View.VISIBLE
                    return@setOnClickListener
                }

                !passwordString.equals(confirmPasswordString, ignoreCase = true) -> {
                    invalidTextView.text = passwordsDonotMatch
                    invalidTextView.visibility = View.VISIBLE
                    return@setOnClickListener
                }
            }

            val token = intent.getStringExtra("token")
            val fkUserId = intent.getIntExtra("fkUserId", 0)
            val isPhoneStr = if (isPhone) "1" else "0"

            changePasswordByOtp(
                this,
                fkUserId,
                isPhoneStr,
                token!!,
                passwordString,
                "changePassword"
            )
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("changePassword", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                showToast(resources.getString(R.string.str_password_changed))
                invalidTextView.visibility = View.GONE
                val intent = Intent(this, LoginActivityNew::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }

    }

    override fun onImeBack(ctrl: EditTextBackEvent?, text: String?) {

    }
}