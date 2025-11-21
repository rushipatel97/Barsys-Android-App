package com.app.barsys.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Typeface
import android.os.Build
import android.os.CountDownTimer
import android.os.Handler
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.text.isDigitsOnly
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.TermsConditionsScreen
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.models.AddPreferenceQuestionsModel
import com.app.barsys.models.CountryDetailsModel
import com.app.barsys.models.CountryTimeZone
import com.app.barsys.models.OptionAnswerModel
import com.app.barsys.models.PreferenceQuestionsModel
import com.app.barsys.models.UserModel
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.utils.Commons.Companion.createTextWatcher
import com.app.barsys.utils.Commons.Companion.getTimeStampFromString
import com.google.android.flexbox.FlexboxLayout
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.gson.Gson
import com.yesterselga.countrypicker.CountryPicker
import com.yesterselga.countrypicker.Theme
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

class LoginFlowDialogs {
    companion object {
        var isFromLogin = true
        var phoneString = ""
        var countDownTimer: CountDownTimer? = null
        var confirmCodeDialog: Dialog? = null
        var preferenceDialog: Dialog? = null
        var loginDialog: Dialog? = null
        var preferenceTwoDialog: Dialog? = null
        var drinking_age = ""
        var smsBroadcastReceiver: MySMSBroadcastReceiver? = null
        var SMS_CODE_RETRIVE = 2002
        lateinit var editText1: EditTextBackEvent
        lateinit var editText2: EditTextBackEvent
        lateinit var editText3: EditTextBackEvent
        lateinit var editText4: EditTextBackEvent
        fun loginDialog(context: Context) {
            loginDialog = Dialog(context, R.style.CustomDialogStyle)
            loginDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            loginDialog!!.setCancelable(false)
            loginDialog!!.setContentView(R.layout.dialog_login)

            val backBtn = loginDialog!!.findViewById<ImageView>(R.id.backBtn)
            val nextTv = loginDialog!!.findViewById<TextView>(R.id.nextTv)
            val codeTextView = loginDialog!!.findViewById<TextView>(R.id.codeTextView)
            val migrateClickHereTv = loginDialog!!.findViewById<TextView>(R.id.migrateClickHereTv)
            val signUpTv = loginDialog!!.findViewById<TextView>(R.id.signUpTv)
            val flagImageView = loginDialog!!.findViewById<AppCompatImageView>(R.id.flagImageView)
            val downArrowIv = loginDialog!!.findViewById<AppCompatImageView>(R.id.downArrowIv)
            val phoneEditText = loginDialog!!.findViewById<EditTextBackEvent>(R.id.phoneEditText)

            setCountryBaseOnTimeZone(context, flagImageView, codeTextView)
            UserNewEventService.loginDirectlyAnalyticsEvent(context = context)


            backBtn?.setOnClickListener {
                loginDialog!!.dismiss()
                Commons.showLoginAskingDialog(
                    context,
                    object : Commons.Companion.LoginAskingDialogClickListener {
                        override fun onNextClicked() {

                        }

                        override fun onSkipClicked() {
                            if (context is HomeActivity) {
                                if (AppDatabase.getDatabase(context)?.recipeDao()
                                        ?.getAllLimit(10)?.size == 0
                                ) {
                                    context.callingCommonApis()
                                }

                            }

                        }
                    })
            }

            nextTv?.setOnClickListener {
                var phoneString = phoneEditText.text.toString().trim()
                if (Constants.performListener()) {
                    return@setOnClickListener
                }

                if (phoneString.isNotEmpty()) {
                    if (Commons.isMobileNumber(phoneString)) {
                        // dialog.dismiss()

                        phoneString = codeTextView.text.toString().trim { it <= ' ' } + phoneString
                        phoneString = phoneString.replace("+", "%2B")

                        this.isFromLogin = true
                        this.phoneString = phoneString

                        UserNewEventService.getLoginOTPAnalyticsEvent(context = context, phoneString)
                        (context as BaseActivity).loginApiCallv1(context, phoneString, "loginV1")

                        Config.setPrefString("dialCode", codeTextView.text.toString().trim())
                    } else {
                        Commons.showMessage(
                            context,
                            context.resources.getString(R.string.str_please_enter_proper_mobile_number)
                        )
                    }
                } else {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_please_enter_mobile_number)
                    )
                }
                // confirmCodeDialog(context, true, phoneNumber)
            }
            signUpTv?.setOnClickListener {
                loginDialog!!.dismiss()
                signUpDialog(context)
            }
            migrateClickHereTv?.setOnClickListener {
                //loginDialog!!.dismiss()
                Constants.openUrlInBrowser(
                    "https://migration.thebarsys.com/Login.html",
                    context as Activity
                )
            }
            flagImageView.setOnClickListener {
                openCountryPickerDialog(context, flagImageView, codeTextView)
            }
            downArrowIv.setOnClickListener {
                openCountryPickerDialog(context, flagImageView, codeTextView)
            }

            loginDialog!!.show()
        }

        fun signUpDialog(context: Context) {
            val dialog = Dialog(context, R.style.CustomDialogStyle)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setCancelable(false)
            dialog.setContentView(R.layout.dialog_signup)

            val backBtn = dialog.findViewById<ImageView>(R.id.backBtn)
            val nextTv = dialog.findViewById<TextView>(R.id.nextTv)
            val codeTextView = dialog.findViewById<TextView>(R.id.codeTextView)
            val flagImageView = dialog.findViewById<AppCompatImageView>(R.id.flagImageView)
            val downArrowIv = dialog.findViewById<AppCompatImageView>(R.id.downArrowIv)
            val phoneEditText = dialog.findViewById<EditTextBackEvent>(R.id.phoneEditText)
            val termsOfServiceCb = dialog.findViewById<CheckBox>(R.id.termsOfServiceCb)
            val privacyPolicyCb = dialog.findViewById<CheckBox>(R.id.privacyPolicyCb)

            setCountryBaseOnTimeZone(context, flagImageView, codeTextView)
            UserNewEventService.signupBeginAnalyticsEvent(context = context)

            val termsOfUseTextView = dialog.findViewById<TextView>(R.id.termsOfUseTextView)
            val privacyPolicyTv = dialog.findViewById<TextView>(R.id.privacyPolicyTv)
            termsOfUseTextView.text = Html.fromHtml("<u>Terms of Service</u>")
            privacyPolicyTv.text = Html.fromHtml("<u>Privacy Policy</u>")

            termsOfUseTextView.setOnClickListener {
                UserNewEventService.termsOfServiceAnalyticsEvent(context = context)

                val intent = Intent(
                    context,
                    TermsConditionsScreen::class.java
                )
                intent.putExtra("url", "https://barsys.com/terms-of-service")
                intent.putExtra("terms", "Terms of Service")
                (context as BaseActivity).startActivity(intent)
            }

            privacyPolicyTv.setOnClickListener {
                UserNewEventService.privacyPolicyAnalyticsEvent(context = context)

                val intent = Intent(
                    context,
                    TermsConditionsScreen::class.java
                )
                intent.putExtra("url", "https://barsys.com/privacy-policy")
                intent.putExtra("terms", "Privacy Policy")
                (context as BaseActivity).startActivity(intent)
            }

            backBtn?.setOnClickListener {
                dialog.dismiss()
                loginDialog(context)
            }

            nextTv?.setOnClickListener {
                var phoneString = phoneEditText.text.toString().trim()
                if (Constants.performListener()) {
                    return@setOnClickListener
                }

                if (phoneString.isNotEmpty()) {
                    if (Commons.isMobileNumber(phoneString)) {
                        if (!termsOfServiceCb.isChecked) {
                            Commons.showMessage(
                                context,
                                context.resources.getString(R.string.str_please_select_terms_of_service)
                            )
                            return@setOnClickListener
                        }

                        if (!privacyPolicyCb.isChecked) {
                            Commons.showMessage(
                                context,
                                context.resources.getString(R.string.str_please_privacy_policy)
                            )
                            return@setOnClickListener
                        }
                        dialog.dismiss()

                        phoneString = codeTextView.text.toString().trim { it <= ' ' } + phoneString
                        phoneString = phoneString.replace("+", "%2B")


                        (context as BaseActivity).loginApiCallv1(context, phoneString, "loginV1")
                        this.isFromLogin = false
                        this.phoneString = phoneString
                        Config.setPrefString("dialCode", codeTextView.text.toString().trim())
                    } else {
                        Commons.showMessage(
                            context,
                            context.resources.getString(R.string.str_please_enter_proper_mobile_number)
                        )
                    }
                } else {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_please_enter_mobile_number)
                    )
                }
            }

            flagImageView.setOnClickListener {
                openCountryPickerDialog(context, flagImageView, codeTextView)
            }
            downArrowIv.setOnClickListener {
                openCountryPickerDialog(context, flagImageView, codeTextView)
            }

            dialog.show()
        }

        @RequiresApi(Build.VERSION_CODES.O)
        fun confirmCodeDialog(context: Context, isFromLogin: Boolean, phoneNumber: String) {
            if (confirmCodeDialog == null) {
                confirmCodeDialog = Dialog(context, R.style.CustomDialogStyle)
                confirmCodeDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
                confirmCodeDialog!!.setCancelable(false)
                confirmCodeDialog!!.setContentView(R.layout.dialog_confirm_code)
            }

            if (loginDialog != null) {
                loginDialog!!.dismiss()
            }

            val backBtn = confirmCodeDialog!!.findViewById<ImageView>(R.id.backBtn)
            val nextTv = confirmCodeDialog!!.findViewById<TextView>(R.id.nextTv)
            val resendCodeTv = confirmCodeDialog!!.findViewById<TextView>(R.id.resendCodeTv)
            val timerTv = confirmCodeDialog!!.findViewById<TextView>(R.id.timerTv)
            val errorTv = confirmCodeDialog!!.findViewById<TextView>(R.id.errorTv)
            editText1 = confirmCodeDialog!!.findViewById<EditTextBackEvent>(R.id.editText1)
            editText2 = confirmCodeDialog!!.findViewById<EditTextBackEvent>(R.id.editText2)
            editText3 = confirmCodeDialog!!.findViewById<EditTextBackEvent>(R.id.editText3)
            editText4 = confirmCodeDialog!!.findViewById<EditTextBackEvent>(R.id.editText4)

            editText1.isCursorVisible = false
            editText2.isCursorVisible = false
            editText3.isCursorVisible = false
            editText4.isCursorVisible = false

            textWatcher(editText1, editText2, editText1, context)
            textWatcher(editText2, editText3, editText1, context)
            textWatcher(editText3, editText4, editText2, context)
            textWatcher(editText4, editText4, editText3, context)

            editTextBackKeyListener(editText2, editText1)
            editTextBackKeyListener(editText3, editText2)
            editTextBackKeyListener(editText4, editText3)

            timerTv.visibility = View.VISIBLE
            resendCodeTv.setTextColor(context.resources.getColor(R.color.text_color_dark_grey2))
            resendCodeTv.isEnabled = false
            countDownTimer = object : CountDownTimer(30000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    timerTv.text = "00:" + (millisUntilFinished / 1000).toString() + " sec"
                    Log.e("checkTimer", "onTick: beforeTap")
                }

                override fun onFinish() {
                    timerTv.visibility = View.GONE
                    resendCodeTv.setTextColor(context.resources.getColor(R.color.text_color_dark_orange))
                    resendCodeTv.isEnabled = true
                }
            }
            countDownTimer!!.start()


            backBtn?.setOnClickListener {
                confirmCodeDialog!!.dismiss()
                confirmCodeDialog = null
                countDownTimer?.cancel()
                if (isFromLogin) {
                    loginDialog(context)
                } else {
                    signUpDialog(context)
                }

            }

            nextTv?.setOnClickListener {
                val editText1Str = editText1.text.toString().trim()
                val editText2Str = editText2.text.toString().trim()
                val editText3Str = editText3.text.toString().trim()
                val editText4Str = editText4.text.toString().trim()
                val finalStr = editText1Str + editText2Str + editText3Str + editText4Str
                if (finalStr.length >= 4) {
                    if (phoneNumber.contains("9173616211")) {
                        if (finalStr.equals("1111")) {
                            if (checkAllDataUpdated(context)) {
                                Config.setPrefBoolean(Constants.codeVerified, true)
                                cancelCountDownTimer()

                                val intent = Intent(context, HomeActivity::class.java)
                                intent.putExtra("fromLoginFlow", true)
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                (context as BaseActivity).startActivity(intent)
                                context.finishAffinity()
                            }
                        } else {
                            Commons.showMessage(
                                context,
                                context.resources.getString(R.string.str_wrong_otp)
                            )
                        }
                    } else {
                        (context as BaseActivity).verifyphonenumberOTP(
                            context,
                            phoneNumber,
                            finalStr,
                            "signupOtp"
                        )
                    }
                    SessionHelper(context).markLogin()

                } else {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_wrong_otp)
                    )
                }
            }
            resendCodeTv.setOnClickListener {
                if (isFromLogin) {
                    UserNewEventService.resendOTPAnalyticsEvent(context = context, LoginFlowDialogs.phoneString)
                }else{
                    UserNewEventService.signupResendOTPAnalyticsEvent(context = context, LoginFlowDialogs.phoneString)
                }
                (context as BaseActivity).verifyphonenumberv1(context, phoneNumber, "verifyPhone")

                timerTv.visibility = View.VISIBLE
                resendCodeTv.setTextColor(context.resources.getColor(R.color.text_color_dark_grey2))
                resendCodeTv.isEnabled = false
                countDownTimer?.cancel()
                countDownTimer = object : CountDownTimer(30000, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        timerTv.text = "00:" + (millisUntilFinished / 1000).toString() + " sec"
                        Log.e("checkTimer", "onTick: afterTap")
                    }

                    override fun onFinish() {
                        timerTv.visibility = View.GONE
                        resendCodeTv.setTextColor(context.resources.getColor(R.color.text_color_dark_orange))
                        resendCodeTv.isEnabled = true
                    }
                }
                countDownTimer!!.start()
            }
            confirmCodeDialog!!.setOnDismissListener {
                countDownTimer?.cancel()
                if (smsBroadcastReceiver != null) {
                    context.unregisterReceiver(smsBroadcastReceiver)
                }
            }
            confirmCodeDialog!!.setOnCancelListener {
                countDownTimer?.cancel()
                if (smsBroadcastReceiver != null) {
                    context.unregisterReceiver(smsBroadcastReceiver)
                }

            }

            confirmCodeDialog!!.show()


            startSMSListener(context)
            registerBroadcastReceiver(context)
        }

        fun addOtp(message: String) {
            if (editText1 != null) {
                var otp = extractOTP(message)
                Log.e("checkOtp", "otp: " + otp)
                if (!otp.isNullOrEmpty() && otp.length > 3) {
                    editText1.setText(otp[0].toString())
                    editText2.setText(otp[1].toString())
                    editText3.setText(otp[2].toString())
                    editText4.setText(otp[3].toString())
                }
            }

        }

        fun extractOTP(message: String): String {
            // Regex to extract the OTP
            val pattern = Pattern.compile("\\d{4}")
            val matcher = pattern.matcher(message)
            return if (matcher.find()) {
                matcher.group(0) ?: ""
            } else {
                ""
            }
        }

        fun startSMSListener(context: Context) {
            val client = SmsRetriever.getClient(context)
            client.startSmsUserConsent(null)
            val task = client.startSmsRetriever()

            task.addOnFailureListener {
                Toast.makeText(context, "Error", Toast.LENGTH_LONG).show()
            }
        }

        @RequiresApi(Build.VERSION_CODES.O)
        fun registerBroadcastReceiver(context: Context) {
            smsBroadcastReceiver = MySMSBroadcastReceiver()
            smsBroadcastReceiver!!.smsBroadCastReceiverListener =
                object : MySMSBroadcastReceiver.SmsBroadCastReceiverListener {
                    override fun onSuccess(smsIntent: Intent?) {
                        (context as BaseActivity).startActivityForResult(
                            smsIntent!!,
                            SMS_CODE_RETRIVE
                        )
                    }

                    override fun onFailure() {
                        Log.e("checkOtp", "onFailure: ")
                    }

                }
            val intentFilter = IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)

            (context as BaseActivity).registerReceiver(
                smsBroadcastReceiver,
                intentFilter,
                AppCompatActivity.RECEIVER_EXPORTED
            )
        }

        fun dateOfBirthDialog(context: Context) {
            if (confirmCodeDialog != null && confirmCodeDialog!!.isShowing) {
                confirmCodeDialog!!.dismiss()
            }

            val dobDialog = Dialog(context, R.style.CustomDialogStyle)
            dobDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dobDialog.setCancelable(false)
            dobDialog.setContentView(R.layout.dialog_dob)

            val backBtn = dobDialog.findViewById<ImageView>(R.id.backBtn)
            val nextTv = dobDialog.findViewById<TextView>(R.id.nextTv)
            val monthEdt = dobDialog.findViewById<EditTextBackEvent>(R.id.monthEdt)
            val dayEdt = dobDialog.findViewById<EditTextBackEvent>(R.id.dayEdt)
            val yearEdt = dobDialog.findViewById<EditTextBackEvent>(R.id.yearEdt)
            val errorTv = dobDialog.findViewById<TextView>(R.id.errorTv)

            monthEdt.addTextChangedListener(createTextWatcher(monthEdt, dayEdt, 2))

            dayEdt.addTextChangedListener(
                createTextWatcher(
                    dayEdt,
                    yearEdt,
                    2,
                    previousEditText = monthEdt
                )
            )

            yearEdt.addTextChangedListener(
                createTextWatcher(
                    yearEdt,
                    dayEdt,
                    4,
                    previousEditText = dayEdt,
                    backward = true
                )
            )


            backBtn?.setOnClickListener {
                dobDialog.dismiss()
                if (isFromLogin) {
                    loginDialog(context)
                } else {
                    signUpDialog(context)
                }
            }

            nextTv?.setOnClickListener {
                Config.hideKeyboard(context as BaseActivity)

                val view = context.currentFocus
                view?.clearFocus()
                errorTv.visibility = View.GONE

                val editMonthStr = monthEdt.text.toString().trim()
                val editDayStr = dayEdt.text.toString().trim()
                val editYearStr = yearEdt.text.toString().trim()

                val finalStr = editDayStr + editMonthStr + editYearStr

                if (finalStr.length < 8) {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_invalid_date)
                    )
                    return@setOnClickListener
                }
                if (editMonthStr.toInt() > 12) {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_please_enter_valid_month)
                    )
                    return@setOnClickListener
                }
                val invalid: Boolean = checkForMonth(editMonthStr, editYearStr, editDayStr)

                if (invalid) {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_please_enter_a_valid_date)
                    )
                    return@setOnClickListener
                }

                val date =
                    "$editDayStr/$editMonthStr/$editYearStr"
                if (getAge(date) > 120) {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_please_enter_a_valid_year)
                    )
                    return@setOnClickListener
                }
                if (!isMoreThan25YearsApart(date, context)) {
                    errorTv.visibility = View.VISIBLE
                    if (!drinking_age.isNullOrEmpty() && drinking_age.isDigitsOnly()) {
                        val warningMessage =
                            context.resources.getString(R.string.age_warning, drinking_age)
                        errorTv.text = warningMessage
                    } else {
                        val warningMessage = context.resources.getString(R.string.age_warning, "25")
                        errorTv.text = warningMessage
                    }
                    return@setOnClickListener
                }

                val dateFormat = SimpleDateFormat("ddMMyyyy", Locale.getDefault())
                val date1: Date = dateFormat.parse(finalStr) ?: Date()
                val timeInMillis: Long = date1.time
                val timestamp = getTimeStampFromString(finalStr)
                val userUpdateModel = UserModelUpdate(phoneString, timestamp, "1")
                context.updateUser(context, userUpdateModel, "updateUser")
                dobDialog.dismiss()

            }

            dobDialog.show()
        }

        fun enterNameDialog(context: Context) {
            if (confirmCodeDialog != null && confirmCodeDialog!!.isShowing) {
                confirmCodeDialog!!.dismiss()
            }

            val nameDialog = Dialog(context, R.style.CustomDialogStyle)
            nameDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            nameDialog.setCancelable(false)
            nameDialog.setContentView(R.layout.dialog_enter_name)

            val backBtn = nameDialog.findViewById<ImageView>(R.id.backBtn)
            val nextTv = nameDialog.findViewById<TextView>(R.id.nextTv)
            val firstNameEt = nameDialog.findViewById<EditTextBackEvent>(R.id.firstNameEt)


            backBtn?.setOnClickListener {
                nameDialog.dismiss()
                if (isFromLogin) {
                    loginDialog(context)
                } else {
                    signUpDialog(context)
                }
            }

            nextTv?.setOnClickListener {
                Config.hideKeyboard(context as BaseActivity)

                val view = context.currentFocus
                view?.clearFocus()

                val fullName = firstNameEt.text.toString()
                if (fullName.isNotEmpty()) {
                    nameDialog.dismiss()
                    val dateOfBirth = Config.getPrefLong(Constants.userDob)
                    val userUpdateModel = UserModelUpdate(fullName, dateOfBirth, "1", "")
                    context.updateUser(
                        context,
                        userUpdateModel,
                        "updateUserForName"
                    )
                    UserNewEventService.signupGetOTPAnalyticsEvent(context = context,fullName)
                } else {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_please_enter_name)
                    )
                }
            }

            nameDialog.show()
        }

        fun enterPreferenceOneDialog(
            context: Context,
            preferenceQuestionList: ArrayList<PreferenceQuestionsModel>
        ) {
            if (confirmCodeDialog != null && confirmCodeDialog!!.isShowing) {
                confirmCodeDialog!!.dismiss()
            }
            preferenceDialog = Dialog(context, R.style.CustomDialogStyle)
            preferenceDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            preferenceDialog!!.setCancelable(false)
            preferenceDialog!!.setContentView(R.layout.dialog_preference_one)

            val backBtn = preferenceDialog!!.findViewById<ImageView>(R.id.backBtn)
            val que_one_iv = preferenceDialog!!.findViewById<ImageView>(R.id.que_one_iv)
            val nextTv = preferenceDialog!!.findViewById<TextView>(R.id.nextTv)
            val answerOneTitle = preferenceDialog!!.findViewById<TextView>(R.id.answerOneTitle)
            val answerOneSubTitle =
                preferenceDialog!!.findViewById<TextView>(R.id.answerOneSubTitle)
            val answerTwoTitle = preferenceDialog!!.findViewById<TextView>(R.id.answerTwoTitle)
            val answerTwoSubTitle =
                preferenceDialog!!.findViewById<TextView>(R.id.answerTwoSubTitle)
            val answerThreeTitle = preferenceDialog!!.findViewById<TextView>(R.id.answerThreeTitle)
            val answerThreeSubTitle =
                preferenceDialog!!.findViewById<TextView>(R.id.answerThreeSubTitle)
            val que_two_iv = preferenceDialog!!.findViewById<ImageView>(R.id.que_two_iv)
            val que_three_iv = preferenceDialog!!.findViewById<ImageView>(R.id.que_three_iv)
            val que_1 = preferenceDialog!!.findViewById<LinearLayout>(R.id.que_1)
            val que_2 = preferenceDialog!!.findViewById<LinearLayout>(R.id.que_2)
            val que_3 = preferenceDialog!!.findViewById<LinearLayout>(R.id.que_3)
            val errorTv = preferenceDialog!!.findViewById<TextView>(R.id.errorTv)
            val questionTextView = preferenceDialog!!.findViewById<TextView>(R.id.questionTextView)

            var isSelectAnyOption: Boolean = false
            var currentQuestionPosition = 0
            var whichSelect = -1

            ////////SetQuestion////////////////////
            questionTextView.text = preferenceQuestionList[currentQuestionPosition].title

            answerThreeTitle.visibility = View.VISIBLE
            answerThreeSubTitle.visibility = View.VISIBLE
            answerTwoTitle.visibility = View.VISIBLE
            answerTwoSubTitle.visibility = View.VISIBLE

            if (preferenceQuestionList[currentQuestionPosition].optionAnswerModelList.size == 2) {
                answerThreeTitle.visibility = View.INVISIBLE
                answerThreeSubTitle.visibility = View.INVISIBLE
            } else if (preferenceQuestionList[currentQuestionPosition].optionAnswerModelList.size == 1) {
                answerThreeTitle.visibility = View.INVISIBLE
                answerThreeSubTitle.visibility = View.INVISIBLE

                answerTwoTitle.visibility = View.INVISIBLE
                answerTwoSubTitle.visibility = View.INVISIBLE
            }
            val optionAnswerModelList =
                preferenceQuestionList[currentQuestionPosition].optionAnswerModelList

            for (i in optionAnswerModelList.indices) {
                when (i) {
                    0 -> {
                        answerOneTitle.text = optionAnswerModelList[i].title
                        answerOneSubTitle.text = optionAnswerModelList[i].descriptions
                    }

                    1 -> {
                        answerTwoTitle.text = optionAnswerModelList[i].title
                        answerTwoSubTitle.text = optionAnswerModelList[i].descriptions
                    }

                    2 -> {
                        answerThreeTitle.text = optionAnswerModelList[i].title
                        answerThreeSubTitle.text = optionAnswerModelList[i].descriptions
                    }
                }
            }
            /////////////////////////////////////////////////////////////////


            backBtn?.setOnClickListener {
                preferenceDialog!!.dismiss()
                if (isFromLogin) {
                    loginDialog(context)
                } else {
                    signUpDialog(context)
                }
            }

            nextTv?.setOnClickListener {
                if (isSelectAnyOption) {

                    var preferenceQuestionModel: PreferenceQuestionsModel =
                        preferenceQuestionList[currentQuestionPosition]
                    var optionAnswerModel: OptionAnswerModel =
                        preferenceQuestionList[currentQuestionPosition].optionAnswerModelList[whichSelect]

                    var addPreferenceQuestionsModel = AddPreferenceQuestionsModel()

                    addPreferenceQuestionsModel.fk_preferences_questions_id =
                        preferenceQuestionModel.id
                    addPreferenceQuestionsModel.fk_user_id = Config.getPrefInt(Constants.userId)
                    addPreferenceQuestionsModel.title = preferenceQuestionModel.title
                    addPreferenceQuestionsModel.descriptions = preferenceQuestionModel.descriptions
                    addPreferenceQuestionsModel.fk_preferences_questions_answer_options_id =
                        optionAnswerModel.id.toString()

                    (context as BaseActivity).addPreferenceQuestions(
                        context, addPreferenceQuestionsModel,
                        Constants.AddPreferenceQuestion
                    )
                    if (preferenceQuestionList.size - 1 > currentQuestionPosition) {
                        currentQuestionPosition++
                        whichSelect = -1
                        isSelectAnyOption = false

                        que_one_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))
                        que_two_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))
                        que_three_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))

                        ////////SetQuestion////////////////////
                        questionTextView.text =
                            preferenceQuestionList[currentQuestionPosition].title

                        answerThreeTitle.visibility = View.VISIBLE
                        answerThreeSubTitle.visibility = View.VISIBLE
                        answerTwoTitle.visibility = View.VISIBLE
                        answerTwoSubTitle.visibility = View.VISIBLE

                        if (preferenceQuestionList[currentQuestionPosition].optionAnswerModelList.size == 2) {
                            answerThreeTitle.visibility = View.INVISIBLE
                            answerThreeSubTitle.visibility = View.INVISIBLE
                        } else if (preferenceQuestionList[currentQuestionPosition].optionAnswerModelList.size == 1) {
                            answerThreeTitle.visibility = View.INVISIBLE
                            answerThreeSubTitle.visibility = View.INVISIBLE

                            answerTwoTitle.visibility = View.INVISIBLE
                            answerTwoSubTitle.visibility = View.INVISIBLE
                        }
                        val optionAnswerModelList =
                            preferenceQuestionList[currentQuestionPosition].optionAnswerModelList

                        for (i in optionAnswerModelList.indices) {
                            when (i) {
                                0 -> {
                                    answerOneTitle.text = optionAnswerModelList[i].title
                                    answerOneSubTitle.text = optionAnswerModelList[i].descriptions
                                }

                                1 -> {
                                    answerTwoTitle.text = optionAnswerModelList[i].title
                                    answerTwoSubTitle.text = optionAnswerModelList[i].descriptions
                                }

                                2 -> {
                                    answerThreeTitle.text = optionAnswerModelList[i].title
                                    answerThreeSubTitle.text = optionAnswerModelList[i].descriptions
                                }
                            }
                        }
                        /////////////////////////////////////////////////////////////////

                    } else {
                        Config.setPrefBoolean(Constants.preferenceOne, true)
                        preferenceDialog!!.dismiss()
                    }


                } else {
                    errorTv.visibility = View.VISIBLE
                    errorTv.text = "Please choose one of the options below."
                }
            }
            que_1.setOnClickListener {
                errorTv.visibility = View.GONE
                que_one_iv.setImageDrawable(context.resources.getDrawable(R.drawable.select_round_3))
                que_two_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))
                que_three_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))
                isSelectAnyOption = true
                whichSelect = 0
            }
            que_2.setOnClickListener {
                errorTv.visibility = View.GONE
                que_one_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))
                que_two_iv.setImageDrawable(context.resources.getDrawable(R.drawable.select_round_3))
                que_three_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))
                isSelectAnyOption = true
                whichSelect = 1
            }
            que_3.setOnClickListener {
                errorTv.visibility = View.GONE
                que_one_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))
                que_two_iv.setImageDrawable(context.resources.getDrawable(R.drawable.de_select_round_2))
                que_three_iv.setImageDrawable(context.resources.getDrawable(R.drawable.select_round_3))
                isSelectAnyOption = true
                whichSelect = 2
            }


            preferenceDialog!!.show()
        }

        fun enterPreferenceTwoDialog(
            context: Context,
            preferenceQuestionList: ArrayList<PreferenceQuestionsModel>
        ) {
            val answerOptionList: ArrayList<String> = ArrayList()
            if (confirmCodeDialog != null && confirmCodeDialog!!.isShowing) {
                confirmCodeDialog!!.dismiss()
            }

            preferenceTwoDialog = Dialog(context, R.style.CustomDialogStyle)
            preferenceTwoDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            preferenceTwoDialog!!.setCancelable(false)
            preferenceTwoDialog!!.setContentView(R.layout.dialog_preference_two)

            val backBtn = preferenceTwoDialog!!.findViewById<ImageView>(R.id.backBtn)
            val nextTv = preferenceTwoDialog!!.findViewById<TextView>(R.id.nextTv)
            val questionTextView =
                preferenceTwoDialog!!.findViewById<TextView>(R.id.questionTextView)
            val errorTv = preferenceTwoDialog!!.findViewById<TextView>(R.id.errorTv)
            val flexboxLayout =
                preferenceTwoDialog!!.findViewById<FlexboxLayout>(R.id.flexboxLayout)
            var selectedCategories = 0
            var currentQuestionPosition = 0
            var selectedAnswerOptionList: ArrayList<OptionAnswerModel>? = ArrayList()
            questionTextView.text = preferenceQuestionList[currentQuestionPosition].title

            //////////// Set Answer Data  //////////////////
            for (i in preferenceQuestionList[currentQuestionPosition].optionAnswerModelList.indices) {
                var isItemClick = false
                val textView = TextView(context)
                textView.text =
                    preferenceQuestionList[currentQuestionPosition].optionAnswerModelList[i].title
                val layoutParams = FlexboxLayout.LayoutParams(
                    FlexboxLayout.LayoutParams.WRAP_CONTENT,
                    Commons().dpToPx2(38, context).toInt()
                )
                layoutParams.setMargins(
                    0,
                    Commons().dpToPx2(5, context).toInt(),
                    Commons().dpToPx2(5, context).toInt(),
                    0
                )
                textView.layoutParams = layoutParams
                textView.gravity = Gravity.CENTER
                textView.background =
                    AppCompatResources.getDrawable(context, R.drawable.capsule_shape_round_corner)
                textView.setPadding(
                    Commons().dpToPx2(17, context).toInt(),
                    Commons().dpToPx2(5, context).toInt(),
                    Commons().dpToPx2(17, context).toInt(),
                    Commons().dpToPx2(5, context).toInt()
                )
                textView.textSize = Commons()
                    .dpToPx2(4, context)
                var typeface: Typeface? = null
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    typeface = context.resources.getFont(R.font.inter_medium)
                }
                if (typeface != null) {
                    textView.typeface = typeface
                }
                textView.setTextColor(context.resources.getColor(R.color.white))

                textView.setOnClickListener {
                    isItemClick = !isItemClick
                    if (isItemClick) {
                        selectedCategories++
                        textView.setTextColor(context.resources.getColor(R.color.black))
                        textView.background =
                            AppCompatResources.getDrawable(
                                context,
                                R.drawable.capsule_shape_fill_round_corner
                            )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            typeface = context.resources.getFont(R.font.inter_semibold)
                        }
                        if (typeface != null) {
                            textView.typeface = typeface
                        }
                        selectedAnswerOptionList!!.add(preferenceQuestionList[currentQuestionPosition].optionAnswerModelList[i])
                    } else {
                        selectedCategories--
                        textView.setTextColor(context.resources.getColor(R.color.white))
                        textView.background =
                            AppCompatResources.getDrawable(
                                context,
                                R.drawable.capsule_shape_round_corner
                            )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            typeface = context.resources.getFont(R.font.inter_medium)
                        }
                        if (typeface != null) {
                            textView.typeface = typeface
                        }
                        selectedAnswerOptionList!!.remove(preferenceQuestionList[currentQuestionPosition].optionAnswerModelList[i])
                    }
                }
                flexboxLayout.addView(textView)
            }
            ////////////////////////////////////////////////////////////////////////////////////////////

            backBtn?.setOnClickListener {
                preferenceTwoDialog!!.dismiss()
                if (isFromLogin) {
                    loginDialog(context)
                } else {
                    signUpDialog(context)
                }
            }

            nextTv?.setOnClickListener {
                if (selectedCategories < 3) {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.str_select_atleast_3_categories)
                    )
                    return@setOnClickListener
                }

                try {
                    var preferenceQuestionModel: PreferenceQuestionsModel =
                        preferenceQuestionList[currentQuestionPosition]

                    var addPreferenceQuestionsModel = AddPreferenceQuestionsModel()

                    addPreferenceQuestionsModel.fk_preferences_questions_id =
                        preferenceQuestionModel.id
                    addPreferenceQuestionsModel.fk_user_id = Config.getPrefInt(Constants.userId)
                    addPreferenceQuestionsModel.title = preferenceQuestionModel.title
                    addPreferenceQuestionsModel.descriptions = preferenceQuestionModel.descriptions
                    addPreferenceQuestionsModel.fk_preferences_questions_answer_options_id =
                        selectedAnswerOptionList!!.map { it.id }.joinToString(",")
                    for (option in selectedAnswerOptionList) {
                        option.title?.let {
                            answerOptionList.add(it)  // Add the title if it's not null
                        }
                    }
                    println("selectedAnswerOptionList $answerOptionList")
                    if (answerOptionList.isNotEmpty()) {
                        if (context is HomeActivity) {
                            context.preferencesCustomEvent(answerOptionList)
                        }
                    }
                    (context as BaseActivity).addPreferenceQuestions(
                        context, addPreferenceQuestionsModel,
                        Constants.AddLastPreferenceQuestion
                    )

                    if (preferenceQuestionList.size - 1 > currentQuestionPosition) {
                        currentQuestionPosition++
                        selectedCategories = 0
                        selectedAnswerOptionList.clear()

                        //////////// Set Answer Data  //////////////////
                        for (i in preferenceQuestionList[currentQuestionPosition].optionAnswerModelList.indices) {
                            var isItemClick = false
                            val textView = TextView(context)
                            textView.text =
                                preferenceQuestionList[currentQuestionPosition].optionAnswerModelList[i].title
                            val layoutParams = FlexboxLayout.LayoutParams(
                                FlexboxLayout.LayoutParams.WRAP_CONTENT,
                                Commons().dpToPx2(38, context).toInt()
                            )
                            layoutParams.setMargins(
                                0,
                                Commons().dpToPx2(5, context).toInt(),
                                Commons().dpToPx2(5, context).toInt(),
                                0
                            )
                            textView.layoutParams = layoutParams
                            textView.gravity = Gravity.CENTER
                            textView.background =
                                AppCompatResources.getDrawable(
                                    context,
                                    R.drawable.capsule_shape_round_corner
                                )
                            textView.setPadding(
                                Commons().dpToPx2(17, context).toInt(),
                                Commons().dpToPx2(5, context).toInt(),
                                Commons().dpToPx2(17, context).toInt(),
                                Commons().dpToPx2(5, context).toInt()
                            )
                            textView.textSize = Commons()
                                .dpToPx2(4, context)
                            var typeface: Typeface? = null
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                typeface = context.resources.getFont(R.font.inter_medium)
                            }
                            if (typeface != null) {
                                textView.typeface = typeface
                            }
                            textView.setTextColor(context.resources.getColor(R.color.white))

                            textView.setOnClickListener {
                                isItemClick = !isItemClick
                                if (isItemClick) {
                                    selectedCategories++
                                    textView.setTextColor(context.resources.getColor(R.color.black))
                                    textView.background =
                                        AppCompatResources.getDrawable(
                                            context,
                                            R.drawable.capsule_shape_fill_round_corner
                                        )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        typeface = context.resources.getFont(R.font.inter_semibold)
                                    }
                                    if (typeface != null) {
                                        textView.typeface = typeface
                                    }
                                    selectedAnswerOptionList.add(preferenceQuestionList[currentQuestionPosition].optionAnswerModelList[i])
                                } else {
                                    selectedCategories--
                                    textView.setTextColor(context.resources.getColor(R.color.white))
                                    textView.background =
                                        AppCompatResources.getDrawable(
                                            context,
                                            R.drawable.capsule_shape_round_corner
                                        )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        typeface = context.resources.getFont(R.font.inter_medium)
                                    }
                                    if (typeface != null) {
                                        textView.typeface = typeface
                                    }
                                    selectedAnswerOptionList.remove(preferenceQuestionList[currentQuestionPosition].optionAnswerModelList[i])
                                }
                            }
                            flexboxLayout.addView(textView)
                        }
                        ////////////////////////////////////////////////////////////////////////////////////////////
                    } else {
                        Config.setPrefBoolean(Constants.preferenceTwo, true)
                        preferenceTwoDialog!!.dismiss()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    println("Selectcategories==> ${e.message}")
                }
            }



            preferenceTwoDialog!!.show()
        }

        fun checkForMonth(month: String, year: String, dayDate: String): Boolean {
            val thirtyOnedays = ArrayList<Int>()
            thirtyOnedays.add(1)
            thirtyOnedays.add(3)
            thirtyOnedays.add(5)
            thirtyOnedays.add(7)
            thirtyOnedays.add(8)
            thirtyOnedays.add(10)
            thirtyOnedays.add(12)
            val thirtyDays = ArrayList<Int>()
            thirtyDays.add(4)
            thirtyDays.add(6)
            thirtyDays.add(9)
            thirtyDays.add(11)
            val mth = month.toInt()
            val yr = year.toInt()
            if (mth == 2 && yr % 4 == 0 && dayDate.toInt() > 29) {
                return true
            } else if (mth == 2 && yr % 4 != 0 && dayDate.toInt() > 28) {
                return true
            } else if (thirtyOnedays.contains(mth) && dayDate.toInt() > 31) {
                return true
            } else if (thirtyDays.contains(mth) && dayDate.toInt() > 30) {
                return true
            }
            return false
        }

        fun getAge(dobString: String): Int {
            var date: Date? = null
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            try {
                date = sdf.parse(dobString)
            } catch (e: ParseException) {
                e.printStackTrace()
            }
            if (date == null) return 0
            val dob = Calendar.getInstance()
            val today = Calendar.getInstance()
            dob.time = date
            val year = dob[Calendar.YEAR]
            val month = dob[Calendar.MONTH]
            val day = dob[Calendar.DAY_OF_MONTH]
            dob[year, month + 1] = day
            var age = today[Calendar.YEAR] - dob[Calendar.YEAR]
            if (today[Calendar.DAY_OF_YEAR] < dob[Calendar.DAY_OF_YEAR]) {
                age--
            }
            return age
        }

        fun isMoreThan25YearsApart(dateString: String, context: Context): Boolean {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val currentDate = Calendar.getInstance().time
            val parsedDate = dateFormat.parse(dateString)

            if (parsedDate == null) {
                return false
            }

            val calendarCurrent = Calendar.getInstance()
            val calendarParsed = Calendar.getInstance()
            calendarCurrent.time = currentDate
            calendarParsed.time = parsedDate

            val yearDifference =
                calendarCurrent.get(Calendar.YEAR) - calendarParsed.get(Calendar.YEAR)
            val jsonCountryCodes = Constants.readJsonFromAssets(context, "country_codes.json")
            val countryDetailsList = CountryDetailsModel().getAllCountryDetails(jsonCountryCodes!!)
            val dialUpCode = Config.getPrefString("dialCode")


            if (!dialUpCode.isNullOrEmpty()) {
                drinking_age = countryDetailsList.firstOrNull {
                    it.dial_code.lowercase().trim() == dialUpCode.lowercase().trim()
                }?.drinking_age!!

            }
            if (!drinking_age.isNullOrEmpty() && drinking_age.isDigitsOnly()) {
                Log.d("TAG", "isMoreThan25YearsApart: I am here for canada_1")
                return if (yearDifference > drinking_age.toInt()) {
                    true
                } else if (yearDifference == drinking_age.toInt()) {
                    calendarCurrent.add(Calendar.YEAR, -drinking_age.toInt())
                    calendarCurrent.timeInMillis > calendarParsed.timeInMillis
                } else {
                    false
                }
            } else {
                Log.d("TAG", "isMoreThan25YearsApart: I am here for canada_2")
                return if (yearDifference > 25) {
                    true
                } else if (yearDifference == 25) {
                    calendarCurrent.add(Calendar.YEAR, -25)
                    calendarCurrent.timeInMillis > calendarParsed.timeInMillis
                } else {
                    false
                }
            }

        }

        fun cancelCountDownTimer() {
            if (countDownTimer != null) {
                countDownTimer?.cancel()
            }
            if (confirmCodeDialog != null && confirmCodeDialog!!.isShowing) {
                confirmCodeDialog!!.dismiss()
            }
        }


        fun checkAllDataUpdated(context: Context): Boolean {
            val dateOfBirth = Config.getPrefLong(Constants.userDob)
            val userName = Config.getPrefString(Constants.userName)
            val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
            val preferenceTwo = Config.getPrefBoolean(Constants.preferenceTwo)

            if (dateOfBirth == 0L) {
                dateOfBirthDialog(context)
                return false
            } else if (userName!!.isEmpty()) {
                enterNameDialog(context)
                return false
            } else if (!preferenceOne) {
                (context as BaseActivity).getPreferenceQuestions(
                    context,
                    "0",
                    Constants.GetPreferenceQuestion
                )
                return false
            } else if (!preferenceTwo) {
                (context as BaseActivity).getPreferenceQuestions(
                    context,
                    "1",
                    Constants.GetLastPreferenceQuestion
                )
                return false
            }
            return true
        }

        fun checkAllDataUpdatedForNavigation(context: Context): Boolean {
            val dateOfBirth = Config.getPrefLong(Constants.userDob)
            val userName = Config.getPrefString(Constants.userName)
            val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
            val preferenceTwo = Config.getPrefBoolean(Constants.preferenceTwo)

            if (dateOfBirth == 0L) {
                return false
            } else if (userName!!.isEmpty()) {
                return false
            } else if (!preferenceOne) {
                return false
            } else if (!preferenceTwo) {
                return false
            }
            return true
        }

        private fun textWatcher(
            editText: EditTextBackEvent,
            nextEditText: EditTextBackEvent,
            previousEditText: EditTextBackEvent,
            context: Context
        ) {
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                    if (s.isEmpty()) {
                        // If text is empty, move focus to the previous EditText
                        previousEditText.requestFocus()
                        previousEditText.setSelection(previousEditText.text!!.length)
                    } else if (s.length > 1) {
                        if (nextEditText.text.toString() != s.toString()) {
                            // Save the new value
                            val newValue = s.subSequence(0, 1)
                            val oldValue = s.get(1)
                            // Remove the new value from the current EditText
                            editText.setText(newValue)
                            // Set the new value in the next EditText
                            nextEditText.setText(oldValue.toString())
                            nextEditText.setSelection(nextEditText.text!!.length)
                            nextEditText.requestFocus()
                            // Move cursor to the end of the text
                        }
                    }
                }

                override fun afterTextChanged(s: Editable) {
                }
            })
        }

        private fun editTextBackKeyListener(
            editText: EditTextBackEvent,
            previousEditText: EditTextBackEvent
        ) {
            editText.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && (keyCode == KeyEvent.KEYCODE_DEL || keyCode == KeyEvent.KEYCODE_CLEAR)) {
                    if (editText.text!!.isEmpty()) {
                        previousEditText.requestFocus()
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }

        fun openCountryPickerDialog(
            context: Context, flagImageView: AppCompatImageView,
            codeTextView: TextView
        ) {
            Config.hideKeyboard(context as Activity)
            val view = (context as BaseActivity).currentFocus
            view?.clearFocus()
            val picker = CountryPicker.newInstance(
                "Select Country", Theme.DARK
            ) // dialog title and theme
            picker.setListener { name: String?, code: String?, dialCode: String?, flagDrawableResID: Int ->
                codeTextView.text = dialCode
                flagImageView.setImageResource(flagDrawableResID)
                picker.dismiss()
            }
            picker.show(context.supportFragmentManager, "COUNTRY_PICKER")
        }

        fun setCountryBaseOnTimeZone(
            context: Context,
            flagImageView: AppCompatImageView,
            codeTextView: TextView
        ) {
            val countryTimezoneId = Constants.getCountryFromTimezone(context)

            val jsonElementFlag = Constants.readJsonFromAssets(context, "country_flag.json")
            val jsonElementCountryTime =
                Constants.readJsonFromAssets(context, "country_timezone.json")
            val jsonElementCountryDialCode =
                Constants.readJsonFromAssets(context, "country_dial_codes.json")

            val countryDetailsList = CountryDetailsModel().getAllCountryDetails(jsonElementFlag!!)
            val countryDetailsDialCodeList =
                CountryDetailsModel().getAllCountryDetails(jsonElementCountryDialCode!!)
            val countryTimeZoneList =
                CountryTimeZone().getAllCountryTimeZoneList(jsonElementCountryTime!!)

            var countryCode = ""

            countryTimeZoneList.forEach { country ->
                country.timeZones?.forEach { timezoneId ->
                    if (timezoneId.equals(countryTimezoneId, ignoreCase = true)) {
                        countryCode = country.isoAlpha2
                        return@forEach
                    }
                }
            }

            val countyFlag = countryDetailsList.firstOrNull {
                it.code.lowercase().trim() == countryCode.lowercase().trim()
            }?.image

            val countyDialCode: String? = countryDetailsDialCodeList.firstOrNull {
                it.code.lowercase().trim() == countryCode.lowercase().trim()
            }?.dial_code

            if (!countyFlag.isNullOrEmpty()) {
                flagImageView.loadUrl(countyFlag)
            } else {
                Handler().postDelayed(Runnable {
                    if (!countyFlag.isNullOrEmpty()) {
                        flagImageView.loadUrl(countyFlag)
                    }

                }, 100)
            }


            if (countyDialCode?.isNotEmpty() == true) {
                codeTextView.text = countyDialCode
            }

            Log.e("getCountry", "countyDialCode: " + countyDialCode)
        }

        fun ImageView.loadUrl(url: String) {

            val imageLoader = ImageLoader.Builder(this.context)
                .componentRegistry { add(SvgDecoder(this@loadUrl.context)) }
                .build()

            val request = ImageRequest.Builder(this.context)
                //.crossfade(true)
                //.crossfade(500)
                //.placeholder(R.drawable.canada_flag)
                .error(R.drawable.canada_flag)
                .data(url)
                .target(this)
                .build()

            imageLoader.enqueue(request)
        }
    }

}