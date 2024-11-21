package com.app.barsys.utils

import android.content.Context
import android.util.DisplayMetrics
import android.widget.Toast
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

//        var cityValue = arrayOf(
//            "ALABAMA",
//            "ARKANSAS",
//            "CONNECTICUT",
//            "DELAWARE",
//            "KANSAS",
//            "KENTUCKY",
//            "MARYLAND",
//            "MINNESOTA",
//            "MISSISSIPPI",
//            "NEW JERSEY",
//            "NEW YORK",
//            "NORTH CAROLINA",
//            "OKLAHOMA",
//            "PENNSYLVANIA",
//            "RHODE ISLAND",
//            "SOUTH CAROLINA",
//            "TENNESSE",
//            "UTAH",
//            "VIRGINIA",
//            "WEST VIRGINIA"
//        )


        var stateValue = arrayOf(
            "AL",
            "AR",
            "CT",
            "DE",
            "KS",
            "KY",
            "MD",
            "MN",
            "MS",
            "NJ",
            "NY",
            "NC",
            "OK",
            "PA",
            "RI",
            "SC",
            "TN",
            "UT",
            "VA",
            "WV"
        )
    }
}
