package com.app.barsys.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.appcompat.widget.AppCompatImageView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.UserModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Commons.Companion.isMobileNumber
import com.app.barsys.utils.Config.Companion.hideKeyboard
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.getCountryFromTimezone
import com.app.barsys.utils.Constants.getCountryShortNameFromTimeZone
import com.app.barsys.utils.EditTextBackEvent
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.yesterselga.countrypicker.CountryPicker
import com.yesterselga.countrypicker.Theme
import java.util.TimeZone

class LoginActivity : BaseActivity(), ResponseInterface {

    private lateinit var bottomLayout: RelativeLayout
    private lateinit var nextTv: TextView
    private lateinit var phoneEditText: EditTextBackEvent
    private lateinit var codeTextView: TextView
    private lateinit var flagImageView: ImageView
    private lateinit var backBtn: ImageView
    private lateinit var downArrowIv: AppCompatImageView
    private lateinit var signupRelativeLayout: RelativeLayout
    private var isFromLogin = true
    private var phoneString = ""
    private var userModel: UserModel? = null
    private lateinit var termsOfServiceCb: AppCompatCheckBox
    private lateinit var privacyPolicyCb: AppCompatCheckBox

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        isFromLogin = intent.getBooleanExtra("isFromLogin", false)

        bottomLayout = findViewById(R.id.bottomLayout)
        nextTv = findViewById(R.id.nextTv)
        phoneEditText = findViewById(R.id.phoneEditText)
        codeTextView = findViewById(R.id.codeTextView)
        flagImageView = findViewById(R.id.flagImageView)
        backBtn = findViewById(R.id.back_btn)
        downArrowIv = findViewById(R.id.downArrowIv)
        signupRelativeLayout = findViewById(R.id.signupRelativeLayout)
        val relativeLayoutSignup = findViewById<RelativeLayout>(R.id.relativeLayoutSignup)
        val titleTextView = findViewById<TextView>(R.id.titleTextView)
        termsOfServiceCb = findViewById(R.id.termsOfServiceCb)
        privacyPolicyCb = findViewById(R.id.privacyPolicyCb)

        val country = getCountryFromTimezone(this)
        val countryShortName = getCountryShortNameFromTimeZone(country!!)
        Log.e("getCountry", ": " + countryShortName)

        signupRelativeLayout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("isFromLogin", false)
            startActivity(intent)
        }

        if (isFromLogin) {
            titleTextView.text = "Login"
            relativeLayoutSignup.visibility = View.GONE
        } else {
            titleTextView.text = "Sign Up"
            relativeLayoutSignup.visibility = View.VISIBLE
            signupRelativeLayout.visibility = View.GONE

            val termsOfUseTextView = findViewById<TextView>(R.id.termsOfUseTextView)
            val privacyPolicyTv = findViewById<TextView>(R.id.privacyPolicyTv)

            termsOfUseTextView.setOnClickListener {
                val intent = Intent(
                    this,
                    TermsConditionsScreen::class.java
                )
                intent.putExtra("url", "https://thebarsys.com/policies/terms-of-service")
                intent.putExtra("terms", "Terms of Service")
                startActivity(intent)
            }

            privacyPolicyTv.setOnClickListener {
                val intent = Intent(
                    this,
                    TermsConditionsScreen::class.java
                )
                intent.putExtra("url", "https://thebarsys.com/policies/privacy-policy")
                intent.putExtra("terms", "Privacy Policy")
                startActivity(intent)
            }
        }

        backBtn.setOnClickListener { finish() }

        nextTv.setOnClickListener {
            if (Constants.performListener()) {
                return@setOnClickListener
            }
            phoneString = phoneEditText.text.toString()
            if (phoneString.isNotEmpty()) {
                if (isMobileNumber(phoneString)) {
                    if (!isFromLogin) {
                        if (!termsOfServiceCb.isChecked) {
                            Commons.showMessage(this, "Please select Terms of Service")
                            return@setOnClickListener
                        }

                        if (!privacyPolicyCb.isChecked) {
                            Commons.showMessage(this, "Please Privacy Policy")
                            return@setOnClickListener
                        }
                    }
                    phoneString = codeTextView.text.toString().trim { it <= ' ' } + phoneString
                    phoneString = phoneString.replace("+", "%2B")
                    if (isFromLogin) {
                        loginApiCallv1(this, phoneString, "loginV1")
                    } else {
                        loginApiCallv1(this, phoneString, "loginV1")
                        // verifyphonenumberv1(this, phoneString, "verifyPhone")
                    }
                } else {
                    Commons.showMessage(this, "Please enter proper Mobile Number")
                }
            } else {
                Commons.showMessage(this, "Please enter Mobile Number")
            }
        }

        flagImageView.setOnClickListener {
            openCountryPickerDialog()
        }
        downArrowIv.setOnClickListener {
            openCountryPickerDialog()
        }

        phoneEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable) {
                val phoneNumber = s.toString()
                if (isMobileNumber(phoneNumber)) {
                    nextTv.text = "Request Verification Code"
                } else {
                    nextTv.text = "Next"
                }
            }
        })
    }

    private fun openCountryPickerDialog() {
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

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("loginV1", ignoreCase = true)) {
            if (isFromLogin) {
                parseLoginSignup(jsonElement, true, phoneString)
            } else {
                Commons.showMessage(
                    this, "User Already Registered."
                )
            }

        } else if (tag.equals("verifyPhone", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                val intent = Intent(this, ConfirmCodeActivity::class.java)
                intent.putExtra("isFromLogin", isFromLogin)
                intent.putExtra("phoneNumber", phoneString)
                startActivity(intent)

                /*val intent = Intent(this, ConfirmCodeActivity::class.java)
                intent.putExtra("phoneNumber", phoneString)
                intent.putExtra("dateOfBirth", userModel?.dateOfBirth)
                intent.putExtra("signup", true)
                intent.putExtra("isGoogleLogin", isFromLogin)
                startActivity(intent)*/
            }
        } else if (tag.equals("verifyPhoneAcc", ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                val intent = Intent(this, ConfirmCodeActivity::class.java)
                intent.putExtra("isFromLogin", isFromLogin)
                intent.putExtra("phoneNumber", phoneString)
                startActivity(intent)
            }
        } else if (tag.equals("updateUser", ignoreCase = true)) {
            /*val intent = Intent(this, ConfirmCodeActivity::class.java)
            intent.putExtra("phoneNumber", phoneString)
            intent.putExtra("dateOfBirth", userModel?.dateOfBirth)
            intent.putExtra("signup", true)
            intent.putExtra("isGoogleLogin", isFromLogin)
            startActivity(intent)*/

            val intent = Intent(this, ConfirmCodeActivity::class.java)
            intent.putExtra("isFromLogin", isFromLogin)
            intent.putExtra("phoneNumber", phoneString)
            if (!isFromLogin) {
                userModel = getIntent().getParcelableExtra<UserModel>("userModel")
                userModel?.phone_number = phoneString
                intent.putExtra("userModel", userModel)
            }
            startActivity(intent)
        }
    }

    override fun error(error: String?, tag: String?) {
        if (tag.equals("loginV1", ignoreCase = true)) {
            if (isFromLogin) {
                Commons.showMessage(
                    this, error
                )
            } else {
                verifyphonenumberv1(this, phoneString, "verifyPhone")
            }
        }

    }
}