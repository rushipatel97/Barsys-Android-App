package com.app.barsys.dialogs

import android.app.Dialog
import android.content.Context
import android.graphics.drawable.InsetDrawable
import android.view.Gravity
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat.getDrawable
import com.app.barsys.R

class ErrorDialog(context: Context) : Dialog(context) {
    private var dialog: Dialog = Dialog(context)
    lateinit var message: TextView

    init {
        dialog.setContentView(R.layout.errordialog_layout)
        val okaybtn = dialog.findViewById<TextView>(R.id.okaybtn)
        message = dialog.findViewById<TextView>(R.id.message)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val inset = InsetDrawable(getDrawable(context.resources, R.drawable.dialogbg, null), 60)
        dialog.window!!.setBackgroundDrawable(inset)
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        okaybtn.setOnClickListener {
            dialog.dismiss()
        }
    }

    fun showerror(validationMessage: String) {
        message.text = validationMessage
        dialog.show()
    }

    fun hideerror() {
        dialog.dismiss()
    }
}