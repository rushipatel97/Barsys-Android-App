package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config.hideKeyboard
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EditTextImeBackListener

class ConfirmCodeActivity : AppCompatActivity(), EditTextImeBackListener {

    lateinit var bottomLayout: RelativeLayout
    lateinit var alterDialog: RelativeLayout
    lateinit var editText1: EditTextBackEvent
    lateinit var editText2: EditTextBackEvent
    lateinit var editText3: EditTextBackEvent
    lateinit var editText4: EditTextBackEvent
    lateinit var continueTv: TextView
    lateinit var titleLayout: LinearLayout
    lateinit var try_again_btn: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm_code)

        val isFromLogin = intent.getBooleanExtra("isFromLogin", false)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        backImageView.setOnClickListener { v: View? -> finish() }
        editText1 = findViewById(R.id.editText1)
        editText2 = findViewById(R.id.editText2)
        editText3 = findViewById(R.id.editText3)
        editText4 = findViewById(R.id.editText4)
        continueTv = findViewById(R.id.continueTv)
        bottomLayout = findViewById(R.id.bottomLayout)
        titleLayout = findViewById(R.id.titleLayout)
        alterDialog = findViewById(R.id.alterDialog)
        try_again_btn = findViewById(R.id.try_again_btn)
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
                if (isFromLogin) {
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finishAffinity()
                    Commons.showMessage(this, "Login Successfully")
                } else {
                    val intent = Intent(this, EnterNameActivity::class.java)
                    startActivity(intent)
                    Commons.showMessage(this, "Signup Successfully")
                }

            } else {
                alterDialog.visibility = View.VISIBLE
                bottomLayout.visibility = View.GONE
                titleLayout.visibility = View.GONE
                /*if (finalStr.isNotEmpty()) {
                    Commons.showMessage(this, "Please Enter Proper Otp")
                } else {
                    Commons.showMessage(this, "Please Enter Otp")
                }*/
            }
        }
        try_again_btn.setOnClickListener {
            alterDialog.visibility = View.GONE
            bottomLayout.visibility = View.VISIBLE
            titleLayout.visibility = View.VISIBLE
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
                    Commons().dpToPx(327, this)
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