package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.appcompat.widget.AppCompatButton
import com.app.barsys.R

class OverPouringWarningFor360StationsDialog(
    context: Context,
    setIntent: Int,
    openStation: OpenStation
) : Dialog(context) {
    private val dialog: Dialog = this
    private var hideForSevenDays: Int = 0

    interface OpenStation {
        fun openStation(intentSet: Int)
    }

    init {
        dialog.setContentView(R.layout.dialog_overpouring_warning)
        dialog.window?.setBackgroundDrawableResource(R.color.transparant)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        val btnGotIt = findViewById<AppCompatButton>(R.id.btnGotIt)
        val cbNotReminder = findViewById<CheckBox>(R.id.cbDoNotRemind)

        btnGotIt.setOnClickListener {
            if (hideForSevenDays == 1) {
                val sevenDaysAfterDate = Config.getSevenDaysAfterDate()
                val oneDayAfterDate = Config.set24HoursForOverPouring()
                Config.setPrefLong(Constants.setSevenDaysAfterTime, sevenDaysAfterDate)
                Config.setPrefLong(Constants.setOneDayAfterDate, oneDayAfterDate)
            }
            openStation.openStation(setIntent)
            dialog.dismiss()
        }

        cbNotReminder.setOnCheckedChangeListener { buttonView, isChecked ->
            hideForSevenDays = if (isChecked) {
                1
            } else {
                0
            }
        }
        dialog.show()
    }
}