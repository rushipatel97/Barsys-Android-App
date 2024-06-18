package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.dpToPx
import com.app.barsys.utils.Config.Companion.hideKeyboard
import com.app.barsys.utils.Constants.enterValidEmailAddress
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EditTextImeBackListener
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class ForgotPasswordActivity : BaseActivity(), ResponseInterface, EditTextImeBackListener {
    private lateinit var edittext: EditTextBackEvent
    private lateinit var invalidTextView: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)
        val sendButton: AppCompatButton = findViewById(R.id.sendButton)
        edittext = findViewById(R.id.edittext)
        invalidTextView = findViewById(R.id.invalidTextView)

        edittext.setOnEditTextImeBackListener(this)

        val backImageView: ImageView = findViewById(R.id.backImageView)
        backImageView.setOnClickListener { finish() }

        val relativeLayout: ScrollView = findViewById(R.id.relativeLayout)

        edittext.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                relativeLayout.minimumHeight = dpToPx(620, this)
                relativeLayout.requestLayout()
            } else {
                relativeLayout.minimumHeight = dpToPx(480, this)
                relativeLayout.requestLayout()
            }
        }

        sendButton.setOnClickListener {
            hideKeyboard(this)

            currentFocus?.clearFocus()

            val inputStr = edittext.text.toString().trim()

            when {
                inputStr.isEmpty() -> {
                    invalidTextView.text = "Please enter your email address or phone number"
                    invalidTextView.visibility = View.VISIBLE
                }

                inputStr.matches(Regex("[0-9]+")) -> {
                    if (inputStr.length < 10) {
                        invalidTextView.text = "Please enter valid phone number"
                        invalidTextView.visibility = View.VISIBLE
                    } else {
                        forgotPasswordphone(this, inputStr, "forgotPasswordPhone")
                    }
                }

                !Patterns.EMAIL_ADDRESS.matcher(inputStr).matches() -> {
                    invalidTextView.text = enterValidEmailAddress
                    invalidTextView.visibility = View.VISIBLE
                }

                else -> {
                    forgotPassword(this, inputStr, "forgotPassword")
                }
            }
        }
    }

    override fun onImeBack(ctrl: EditTextBackEvent?, text: String?) {
        if (text.equals("keyboard", ignoreCase = true)) {
            hideKeyboard(this)
        }
        currentFocus?.clearFocus()
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (jsonElement is JsonObject) {
            invalidTextView.visibility = View.GONE

            val fkUserId = Config.getJsonInt(jsonElement.asJsonObject, "fk_user_id")
            val intent = Intent(this, ForgotPasswordView::class.java)
            if (tag.equals("forgotPasswordPhone", ignoreCase = true)) {
                intent.putExtra("phone", true)
            }
            intent.putExtra("text", edittext.text.toString().trim())
            intent.putExtra("fkUserId", fkUserId)
            startActivity(intent)
            finish()
        }
    }
}