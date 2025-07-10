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
        // Regular expression to allow up to 4 digits before the decimal point
        // and up to 2 digits after the decimal point
        val regex = "^\\d{0,4}(\\.\\d{0,2})?$"

        // Build the new string by combining the existing content and the new source
        val newString = dest.toString().substring(0, dstart) + source.toString() + dest.toString()
            .substring(dend)

        // If input is a dot, ensure there are digits before it
        if (source.toString() == ".") {
            if (dstart == 0 || !Character.isDigit(dest[dstart - 1])) {
                return "" // Do not allow dot if no number precedes it
            }
        }

        // If the new string matches the regex (valid input), return null
        return if (newString.matches(regex.toRegex())) {
            null
        } else {
            "" // Reject invalid input
        }
    }
}
