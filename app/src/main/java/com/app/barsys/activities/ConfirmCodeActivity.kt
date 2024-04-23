package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.UserModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config.Companion.hideKeyboard
import com.app.barsys.utils.Constants.SignUpApiCall
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EditTextImeBackListener
import com.google.gson.JsonElement

class ConfirmCodeActivity : BaseActivity(), EditTextImeBackListener, ResponseInterface {

    private lateinit var bottomLayout: RelativeLayout
    private lateinit var alterDialog: RelativeLayout
    private lateinit var editText1: EditTextBackEvent
    private lateinit var editText2: EditTextBackEvent
    private lateinit var editText3: EditTextBackEvent
    private lateinit var editText4: EditTextBackEvent
    private lateinit var continueTv: TextView
    private lateinit var resendCodeTv: TextView
    private lateinit var timerTv: TextView
    private lateinit var titleLayout: LinearLayout
    private lateinit var tryAgainBtn: TextView
    private var isFromLogin: Boolean = false
    var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm_code)

        isFromLogin = intent.getBooleanExtra("isFromLogin", false)

        val backImageView: ImageView = findViewById(R.id.back_btn)
        backImageView.setOnClickListener { finish() }
        editText1 = findViewById(R.id.editText1)
        editText2 = findViewById(R.id.editText2)
        editText3 = findViewById(R.id.editText3)
        editText4 = findViewById(R.id.editText4)
        continueTv = findViewById(R.id.continueTv)
        bottomLayout = findViewById(R.id.bottomLayout)
        titleLayout = findViewById(R.id.titleLayout)
        alterDialog = findViewById(R.id.alterDialog)
        tryAgainBtn = findViewById(R.id.try_again_btn)
        resendCodeTv = findViewById(R.id.resendCodeTv)
        timerTv = findViewById(R.id.timerTv)
        textWatcher(editText1, editText2, editText1)
        textWatcher(editText2, editText3, editText1)
        textWatcher(editText3, editText4, editText2)
        textWatcher(editText4, editText4, editText3)


        continueTv.setOnClickListener {
            val editText1Str = editText1.text.toString().trim()
            val editText2Str = editText2.text.toString().trim()
            val editText3Str = editText3.text.toString().trim()
            val editText4Str = editText4.text.toString().trim()
            val finalStr = editText1Str + editText2Str + editText3Str + editText4Str
            if (finalStr.length >= 4) {
                val phoneNumber = intent.getStringExtra("phoneNumber")
                verifyphonenumberOTP(this, phoneNumber!!, finalStr, "signupOtp")
            } else {
                alterDialog.visibility = View.VISIBLE
                bottomLayout.visibility = View.GONE
                titleLayout.visibility = View.GONE
            }
        }
        resendCodeTv.setOnClickListener {
            val phoneNumber = intent.getStringExtra("phoneNumber")
            verifyphonenumberv1(this, phoneNumber!!, "verifyPhone")
            timerTv.visibility = View.VISIBLE
            resendCodeTv.setTextColor(resources.getColor(R.color.text_color_dark_grey2))
            resendCodeTv.isEnabled = false
            enableTimer()
        }

        tryAgainBtn.setOnClickListener {
            alterDialog.visibility = View.GONE
            bottomLayout.visibility = View.VISIBLE
            titleLayout.visibility = View.VISIBLE
        }
    }

    private fun enableTimer() {
        countDownTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timerTv.text = "00:" + (millisUntilFinished / 1000).toString() + " sec"
            }

            override fun onFinish() {
                timerTv.visibility = View.GONE
                resendCodeTv.setTextColor(resources.getColor(R.color.text_color_dark_orange))
                resendCodeTv.isEnabled = true
            }
        }
        countDownTimer!!.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    private fun textWatcher(
        editText: EditTextBackEvent,
        nextEditText: EditTextBackEvent,
        previousEditText: EditTextBackEvent
    ) {
        editText.setOnEditTextImeBackListener(this)
        editText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                bottomLayout.minimumHeight = Commons().dpToPx(370, this)
                bottomLayout.requestLayout()
            } else {
                bottomLayout.minimumHeight = Commons().dpToPx(327, this)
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

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("signupOtp", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                if (isFromLogin) {
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finishAffinity()
                } else {
                    val userModel = intent.getParcelableExtra<UserModel>("userModel")
                    val phoneNumber = intent.getStringExtra("phoneNumber")
                    userModel?.phone_number = phoneNumber

                    val intent = Intent(this, SignupActivityNew::class.java)
                    intent.putExtra("userModel", userModel)
                    startActivity(intent)
                    finish()
                    //finishAffinity()
                }
            } else {
                showToast("Please enter valid otp");
            }
        } else if (tag.equals(SignUpApiCall, ignoreCase = true)) {
            parseLoginSignup(jsonElement)
        }
    }
}