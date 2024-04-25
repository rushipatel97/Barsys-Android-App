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
            val matcher = pattern.matcher(input)
            return matcher.matches()
        }

        // Function to check if the input is a valid mobile number
        fun isMobileNumber(input: String): Boolean {
            // Assuming a valid mobile number has 10 digits
            return input.matches("\\d{10}".toRegex())
        }

        var pickerValue = arrayOf(
            "PIECE(S)", "PINCH(S)", "TEASPOONS(S)", "STRIP(S)", "DROP(S)", "DASH(S)", "SPLASH(ES)",
            "BARSPOON(S)"
        )
    }
}
