package com.app.barsys.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.DisplayMetrics
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.widget.TextView
import android.widget.Toast
import com.app.barsys.R
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import java.util.regex.Pattern

class Commons {
    fun dpToPx(dp: Int, context: Context): Int {
        val displayMetrics = context.resources.displayMetrics
        return Math.round(dp * (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT))
    }

    fun dpToPx2(dp: Int, context: Context): Float {
        return dp * (context.resources.displayMetrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)
    }

    fun dpToPxForText(dp: Int, context: Context): Float {
        val scale = context.resources.displayMetrics.density
        val textSizeInPx = (dp * scale + 0.5f)
        return textSizeInPx
    }

    companion object {

        fun showMessage(context: Context?, msg: String?) {
            Toast.makeText(context, msg, Toast.LENGTH_LONG)
                .show()
        }

        fun isEmail(input: String?): Boolean {
            val emailRegex =
                "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
            val pattern = Pattern.compile(emailRegex)
            val matcher = pattern.matcher(input!!)
            return matcher.matches()
        }

        fun checkZipCode(input: String?): Boolean {
            val emailRegex =
                "^.{4,6}\$"
            val pattern = Pattern.compile(emailRegex)
            val matcher = pattern.matcher(input!!)
            return matcher.matches()
        }

        fun isHostModeEnable(): Boolean {
            val hostModePassCode = Config.getPrefString(Constants.hostModePassCode)
            if (hostModePassCode!!.isEmpty()) {
                return false
            } else {
                return true
            }
        }


        fun checkPhoneDigits(input: String?): Boolean {
            return input!!.length == 10
        }

        // Function to check if the input is a valid mobile number
        fun isMobileNumber(input: String): Boolean {
            // Assuming a valid mobile number has 10 digits
            return input.matches("\\d{9,10}".toRegex())
        }

        var pickerValue = arrayOf(
            "Piece(s)",
            "Pinch(s)",
            "Teaspoons(s)",
            "Strip(s)",
            "Drop(s)",
            "Dash(s)",
            "Splash(es)",
            "Barspoon(s)"
        )


        var stateValue = arrayOf(
            "AL", //alabama
            "AK", //alaska
            "AR", //arkansas
            "CO", //colorado
            "CT", //connecticut
            "DE", //delaware
            "FL", //florida
            "GA", //georgia
            "ID", //idaho
            "KS", //kansas
            "KY", //kentucky
            "MD", //maryland
            "MN", //minnesota
            "MS", //mississippi
            "MT", //montana
            "NH", //new hampshire
            "NJ", //new jersey
            "NY", //new york
            "NC", //north carolina
            "OH", //ohio
            "OK", //oklahoma
            "OR", //oregon
            "PA", //pennsylvania
            "RI", //rhode island
            "SC", //south carolina
            "TN", //tennessee
            "TX", //texas
            "UT", //utah
            "VT", //vermont
            "VA", //virginia
        )

        interface LoginAskingDialogClickListener {
            fun onNextClicked()
            fun onSkipClicked()
        }

        fun showLoginAskingDialog(
            context: Context,
            listener: LoginAskingDialogClickListener? = null
        ) {
            val dialog = Dialog(context, R.style.CustomDialogStyle)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setCancelable(false)
            dialog.setContentView(R.layout.dialog_login_asking)

            val nextTv = dialog.findViewById<TextView>(R.id.nextTv)
            val skipLoginTv = dialog.findViewById<TextView>(R.id.skipLoginTv)


            nextTv?.setOnClickListener {
                listener?.onNextClicked()
                dialog.dismiss()
                LoginFlowDialogs.loginDialog(context)
                //LoginFlowDialogs.checkAllDataUpdated(context)
            }

            skipLoginTv?.setOnClickListener {
                listener?.onSkipClicked()
                dialog.dismiss()
            }

            dialog.show()
        }

        fun isSuccessLogin(context: Context): Boolean {
            val codeVerified = Config.getPrefBoolean(Constants.codeVerified)
            if (Config.getPrefString(Constants.authToken) != "" && codeVerified) {
                if (LoginFlowDialogs.checkAllDataUpdatedForNavigation(context)) {
                    return true
                } else {
                    return false
                }

            } else {
                return false
            }
        }

        fun createTextWatcher(
            currentEditText: EditTextBackEvent,
            nextEditText: EditTextBackEvent,
            maxLength: Int,
            previousEditText: EditTextBackEvent? = null,
            backward: Boolean = false
        ): TextWatcher {
            return object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                    // No-op
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    // Move to previous EditText if deleting and the current field becomes empty
                    if (s.isNullOrEmpty() && previousEditText != null && before > 0) {
                        currentEditText.clearFocus()
                        previousEditText.requestFocus()
                        previousEditText.setSelection(previousEditText.text!!.length)
                    }
                }

                override fun afterTextChanged(s: Editable?) {
                    // Move to the next field when maxLength is reached
                    if (s != null && s.length == maxLength && !backward) {
                        currentEditText.clearFocus()
                        nextEditText.requestFocus()
                        nextEditText.setSelection(nextEditText.text!!.length)
                    }
                }
            }
        }

    }
}
