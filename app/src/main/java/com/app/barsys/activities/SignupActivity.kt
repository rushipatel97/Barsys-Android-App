//package com.app.barsys.activities
//
//import android.content.Intent
//import androidx.appcompat.app.AppCompatActivity
//import android.os.Bundle
//import android.text.Editable
//import android.text.TextWatcher
//import android.view.View
//import android.widget.CheckBox
//import android.widget.ImageView
//import android.widget.TextView
//import androidx.appcompat.widget.AppCompatCheckBox
//import com.app.barsys.R
//import com.app.barsys.utils.Commons
//import com.app.barsys.utils.Config
//import com.app.barsys.utils.EditTextBackEvent
//import com.yesterselga.countrypicker.CountryPicker
//import com.yesterselga.countrypicker.Theme
//
//class SignupActivity : AppCompatActivity() {
//
//    private lateinit var next_tv: TextView
//    private lateinit var phoneEditText: EditTextBackEvent
//    private lateinit var codeTextView: TextView
//    private lateinit var flagImageView: ImageView
//    private lateinit var termsOfServiceCb: AppCompatCheckBox
//    private lateinit var privacyPolicyCb: AppCompatCheckBox
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_signup)
//
//        val backImageView: ImageView = findViewById(R.id.back_btn)
//        backImageView.setOnClickListener { finish() }
//
//        next_tv = findViewById(R.id.next_tv)
//        phoneEditText = findViewById(R.id.phoneEditText)
//        codeTextView = findViewById(R.id.codeTextView)
//        flagImageView = findViewById(R.id.flagImageView)
//        termsOfServiceCb = findViewById(R.id.termsOfServiceCb)
//        privacyPolicyCb = findViewById(R.id.privacyPolicyCb)
//
//        next_tv.setOnClickListener {
//            val phoneString = phoneEditText.text.toString()
//            if (phoneString.isNotEmpty()) {
//                if (Commons.isMobileNumber(phoneString)) {
//                    if (termsOfServiceCb.isChecked && privacyPolicyCb.isChecked) {
//                        val intent = Intent(this, ConfirmCodeActivity::class.java)
//                        intent.putExtra("isFromLogin", false)
//                        startActivity(intent)
//                    } else {
//                        if (!termsOfServiceCb.isChecked) {
//                            Commons.showMessage(this, "Please select Terms of Service")
//                        } else if (!privacyPolicyCb.isChecked) {
//                            Commons.showMessage(this, "Please Privacy Policy")
//                        }
//                    }
//
//                } else {
//                    Commons.showMessage(this, "Please enter proper Mobile Number")
//                }
//            } else {
//                Commons.showMessage(this, "Please enter Mobile Number")
//            }
//        }
//
//        flagImageView.setOnClickListener {
//            Config.hideKeyboard(this)
//            val view = currentFocus
//            view?.clearFocus()
//            val picker = CountryPicker.newInstance(
//                "Select Country", Theme.DARK
//            ) // dialog title and theme
//            picker.setListener { name: String?, code: String?, dialCode: String?, flagDrawableResID: Int ->
//                codeTextView.text = dialCode
//                flagImageView.setImageResource(flagDrawableResID)
//                picker.dismiss()
//            }
//            picker.show(supportFragmentManager, "COUNTRY_PICKER")
//        }
//
//        phoneEditText.addTextChangedListener(object : TextWatcher {
//            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
//            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
//            }
//
//            override fun afterTextChanged(s: Editable) {
//                var phoneNumber = s.toString()
//                if (Commons.isMobileNumber(phoneNumber)) {
//                    next_tv.text = "Request Verification Code"
//                } else {
//                    next_tv.text = "Next"
//                }
//            }
//        })
//    }
//}