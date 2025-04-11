package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity

class OpenWarningDialog(private val context: Context, text: String, btn_text: String): Dialog(context) {
    private val mContext: Context = context
    private val dialog: Dialog = this
    init {
        dialog.setContentView(R.layout.dialog_warning_for_party_mode_ingredients)
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.window?.setBackgroundDrawableResource(R.color.transparant)
        val layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setLayout(layoutParams.width, layoutParams.height)
        val btnNext = dialog.findViewById<AppCompatButton>(R.id.btnNext)
        val tvPartyModeWarningInfo = dialog.findViewById<TextView>(R.id.tvPartyModeWarningInfo)
        tvPartyModeWarningInfo.text = String.format(text)
        btnNext.text = String.format(btn_text)
        val currentTimeMillis = System.currentTimeMillis()
        btnNext.setOnClickListener {
            if (btn_text == "Continue") {
                if (currentTimeMillis + 5000 < System.currentTimeMillis()) {
                    dialog.dismiss()
                } else {
                    (mContext as BaseActivity).showToast(context.getString(R.string.str_screen_is_loading))
                }
            } else {
                hideDialog()
            }
        }

        dialog.setCancelable(false)
        showDialog()
    }

    fun showDialog() {
        dialog.show()
    }

    fun hideDialog() {
        dialog.dismiss()
    }
}