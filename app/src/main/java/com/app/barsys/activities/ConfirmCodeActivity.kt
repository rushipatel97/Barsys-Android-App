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
import com.app.barsys.utils.Config.hideKeyboard
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EditTextImeBackListener

class ConfirmCodeActivity : AppCompatActivity(), EditTextImeBackListener {

    lateinit var bottomLayout: RelativeLayout
    lateinit var editText1: EditTextBackEvent
    lateinit var editText2: EditTextBackEvent
    lateinit var editText3: EditTextBackEvent
    lateinit var editText4: EditTextBackEvent
    lateinit var subTitleTv: TextView
    lateinit var continueTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /* window.setFlags(
             WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
             WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
         )*/
        setContentView(R.layout.activity_confirm_code)

        val isForEmail = intent.getBooleanExtra("isForEmail", false)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        backImageView.setOnClickListener { v: View? -> finish() }
        editText1 = findViewById(R.id.editText1)
        editText2 = findViewById(R.id.editText2)
        editText3 = findViewById(R.id.editText3)
        editText4 = findViewById(R.id.editText4)
        subTitleTv = findViewById(R.id.subTitleTv)
        continueTv = findViewById(R.id.continueTv)
        bottomLayout = findViewById(R.id.bottomLayout)
        textWatcher(editText1, editText2, editText1)
        textWatcher(editText2, editText3, editText1)
        textWatcher(editText3, editText4, editText2)
        textWatcher(editText4, editText4, editText3)

        if (isForEmail) {
            subTitleTv.text = "Please enter the verification code from the email we just send you."
        } else {
            subTitleTv.text = "Please enter the verification code from the sms we just send you."
        }

        continueTv.setOnClickListener {
            val editText1Str = editText1.text.toString().trim()
            val editText2Str = editText2.text.toString().trim()
            val editText3Str = editText3.text.toString().trim()
            val editText4Str = editText4.text.toString().trim()
            val finalStr = editText1Str + editText2Str + editText3Str + editText4Str
            if (finalStr.length >= 4) {
                val intent = Intent(this, QuestionOneActivity::class.java)
                intent.putExtra("isFromConfirmCode", true)
                startActivity(intent)
                Commons.showMessage(this, "Signup Successfully")
            } else {
                if (finalStr.isNotEmpty()) {
                    Commons.showMessage(this, "Please Enter Proper Otp")
                } else {
                    Commons.showMessage(this, "Please Enter Otp")
                }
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
                    Commons().dpToPx(370, this))
                bottomLayout.requestLayout()
            } else {
                bottomLayout.setMinimumHeight(
                    Commons().dpToPx(327, this))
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
}