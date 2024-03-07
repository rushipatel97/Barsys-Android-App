package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Commons.Companion.isEmail
import com.app.barsys.utils.Commons.Companion.isMobileNumber
import com.app.barsys.utils.Config.hideKeyboard
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EditTextImeBackListener

class LoginActivity : AppCompatActivity(), EditTextImeBackListener {
    lateinit var bottomLayout: RelativeLayout
    lateinit var editText1: EditTextBackEvent
    lateinit var editText2: EditTextBackEvent
    lateinit var editText3: EditTextBackEvent
    lateinit var editText4: EditTextBackEvent
    lateinit var loginEditText: EditTextBackEvent
    lateinit var confirm_code_tv: TextView
    lateinit var signUp_tv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /* window.setFlags(
             WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
             WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
         )*/
        setContentView(R.layout.activity_login)
        bottomLayout = findViewById(R.id.bottomLayout)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        backImageView.setOnClickListener { v: View? -> finish() }
        editText1 = findViewById(R.id.editText1)
        editText2 = findViewById(R.id.editText2)
        editText3 = findViewById(R.id.editText3)
        editText4 = findViewById(R.id.editText4)
        loginEditText = findViewById(R.id.loginEditText)
        confirm_code_tv = findViewById(R.id.confirm_code_tv)
        signUp_tv = findViewById(R.id.signUp_tv)

        textWatcher(editText1, editText2, editText1)
        textWatcher(editText2, editText3, editText1)
        textWatcher(editText3, editText4, editText2)
        textWatcher(editText4, editText4, editText3)
        signUp_tv.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }
        confirm_code_tv.setOnClickListener {
            val inputString = loginEditText.text.toString().trim()
            if (inputString.isNotEmpty()) {
                if (isEmail(inputString)) {
                    checkOtpValidations()
                } else if (isMobileNumber(inputString)) {
                    checkOtpValidations()
                } else {
                    Commons.showMessage(this, "Invalid input")
                }

            } else {
                Commons.showMessage(this, "Please Enter Email id or Mobile number")
            }
        }
    }

    private fun checkOtpValidations() {
        val editText1Str = editText1.text.toString().trim()
        val editText2Str = editText2.text.toString().trim()
        val editText3Str = editText3.text.toString().trim()
        val editText4Str = editText4.text.toString().trim()
        val finalStr = editText1Str + editText2Str + editText3Str + editText4Str
        if (finalStr.length >= 4) {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finishAffinity()
            Commons.showMessage(this, "Login Successfully")
        } else {
            if (finalStr.length >= 1) {
                Commons.showMessage(this, "Please Enter Proper Otp")
            } else {
                Commons.showMessage(this, "Otp Sent!")
            }
        }
    }

    private fun textWatcher(
        editText: EditTextBackEvent,
        nextEditText: EditTextBackEvent,
        previousEditText: EditTextBackEvent
    ) {
        editText.setOnEditTextImeBackListener(this)
        editText.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                bottomLayout.setMinimumHeight(
                    Commons().dpToPx(370, this)
                )
                bottomLayout.requestLayout()
            } else {
                bottomLayout.setMinimumHeight(
                    Commons().dpToPx(270, this)
                )
                bottomLayout.requestLayout()
            }
        }
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (s.length == 1) {
                    nextEditText.requestFocus()
                } else {
                    previousEditText.requestFocus()
                }
            }

            override fun afterTextChanged(s: Editable) {
                val editText1Str = editText1.text.toString().trim()
                val editText2Str = editText2.text.toString().trim()
                val editText3Str = editText3.text.toString().trim()
                val editText4Str = editText4.text.toString().trim()
                val finalStr = editText1Str + editText2Str + editText3Str + editText4Str
                if (finalStr.length >= 4) {
                    confirm_code_tv.text = "Confirm"
                } else {
                    confirm_code_tv.text = "Request OTP"
                }
            }
        })
    }

    override fun onImeBack(ctrl: EditTextBackEvent?, text: String?) {
        if (text.equals("keyboard", ignoreCase = true)) {
            hideKeyboard(this)
        }

        val view = currentFocus
        view?.clearFocus()
    }
}