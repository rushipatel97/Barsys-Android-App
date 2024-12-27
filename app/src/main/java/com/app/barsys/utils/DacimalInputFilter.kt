package com.app.barsys.utils

import android.text.InputFilter
import android.text.Spanned

class DecimalInputFilter : InputFilter {
    override fun filter(
        source: CharSequence,
        start: Int,
        end: Int,
        dest: Spanned,
        dstart: Int,
        dend: Int
    ): String? {
        // Regular expression to allow numbers with up to two decimal places
        val regex = "^(\\d*\\.?\\d{0,2})$"
        val newString = dest.toString().substring(0, dstart) + source.toString() + dest.toString()
            .substring(dend)

        // If input is a dot, ensure there are digits before it
        if (source.toString() == ".") {
            if (dstart == 0 || !Character.isDigit(dest[dstart - 1])) {
                return "" // Do not allow dot if no number precedes it
            }
        }

        // If new string matches the pattern (valid input), return null
        return if (newString.matches(regex.toRegex())) { null } else ""

        // Reject invalid input
    }
}