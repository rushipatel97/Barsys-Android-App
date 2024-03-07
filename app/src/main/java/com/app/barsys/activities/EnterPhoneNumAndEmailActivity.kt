package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Commons.Companion.isEmail
import com.app.barsys.utils.Commons.Companion.isMobileNumber
import com.app.barsys.utils.Config.hideKeyboard
import com.yesterselga.countrypicker.CountryPicker
import com.yesterselga.countrypicker.Theme

class EnterPhoneNumAndEmailActivity : AppCompatActivity() {
    lateinit var titleTv: TextView
    lateinit var subTitleTv: TextView
    lateinit var headerTv: TextView
    lateinit var codeTextView: TextView
    lateinit var next_tx: TextView
    lateinit var back_btn: ImageView
    lateinit var flagImageView: ImageView
    lateinit var phoneNumberLayout: RelativeLayout
    lateinit var phoneEditText: EditText
    lateinit var emailEditText: EditText
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /*window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )*/
        setContentView(R.layout.activity_enter_phone_num_email)

        back_btn = findViewById(R.id.back_btn)
        subTitleTv = findViewById(R.id.subTitleTv)
        titleTv = findViewById(R.id.titleTv)
        headerTv = findViewById(R.id.headerTv)
        phoneEditText = findViewById(R.id.phoneEditText)
        phoneNumberLayout = findViewById(R.id.phoneNumberLayout)
        codeTextView = findViewById(R.id.codeTextView)
        flagImageView = findViewById(R.id.flagImageView)
        emailEditText = findViewById(R.id.emailEditText)
        next_tx = findViewById(R.id.next_tx)
        back_btn.setOnClickListener { finish() }

        val isForEmail = intent.getBooleanExtra("isForEmail", false)
        if (isForEmail) {
            phoneNumberLayout.visibility = View.GONE
            emailEditText.visibility = View.VISIBLE
            headerTv.text = "EMAIL ID"
            titleTv.text = "Your Email"
            subTitleTv.text = "Enter your Email ID and we will send you a confirmation code."
        } else {
            phoneNumberLayout.visibility = View.VISIBLE
            emailEditText.visibility = View.GONE
            headerTv.text = "PHONE NUMBER"
            titleTv.text = "Your Phone"
            subTitleTv.text = "Enter your phone number and we will send you a confirmation code."
        }

        flagImageView.setOnClickListener { v: View? ->
            hideKeyboard(this)
            val view = currentFocus
            view?.clearFocus()
            val picker = CountryPicker.newInstance(
                "Select Country", Theme.DARK
            ) // dialog title and theme
            picker.setListener { name: String?, code: String?, dialCode: String?, flagDrawableResID: Int ->
                codeTextView.text = dialCode
                flagImageView.setImageResource(flagDrawableResID)
                picker.dismiss()
            }
            picker.show(supportFragmentManager, "COUNTRY_PICKER")
        }

        next_tx.setOnClickListener {
            if (isForEmail) {
                val emailString = emailEditText.text.toString()
                if (emailString.isNotEmpty()) {
                    if (isEmail(emailString)) {
                        val intent = Intent(this, ConfirmCodeActivity::class.java)
                        startActivity(intent)
                    } else {
                        Commons.showMessage(this, "Please enter proper Email ID")
                    }
                } else {
                    Commons.showMessage(this, "Please enter Email ID")
                }
            } else {
                val phoneString = phoneEditText.text.toString()
                if (phoneString.isNotEmpty()) {
                    if (isMobileNumber(phoneString)) {
                        val intent = Intent(this, ConfirmCodeActivity::class.java)
                        startActivity(intent)
                    } else {
                        Commons.showMessage(this, "Please enter proper Mobile Number")
                    }
                } else {
                    Commons.showMessage(this, "Please enter Mobile Number")
                }
            }
        }
    }
}