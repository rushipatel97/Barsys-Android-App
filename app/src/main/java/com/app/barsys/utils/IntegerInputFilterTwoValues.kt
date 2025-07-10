package com.app.barsys.utils

import android.text.InputFilter
import android.text.Spanned

class IntegerInputFilterTwoValues : InputFilter {
    override fun filter(
        source: CharSequence,
        start: Int,
        end: Int,
        dest: Spanned,
        dstart: Int,
        dend: Int
    ): String? {
        // Regular expression to allow up to 4 digits (no decimal point)
        val regex = "^\\d{0,2}$"

        // Build the new string by combining the existing content and the new source
        val newString = dest.toString().substring(0, dstart) + source.toString() + dest.toString()
            .substring(dend)

        // If the new string matches the regex (valid input), return null
        return if (newString.matches(regex.toRegex())) {
            null
        } else {
            "" // Reject invalid input
        }
    }
}