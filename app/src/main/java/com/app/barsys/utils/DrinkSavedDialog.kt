package com.app.barsys.utils

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.drawable.InsetDrawable
import android.view.Gravity
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R
import com.app.barsys.activities.MyDrinksActivity

class DrinkSavedDialog(context: Context) : Dialog(context) {
    private var dialog: Dialog = Dialog(context)
    lateinit var message: TextView

    init {
        dialog.setContentView(R.layout.dialog_save_drink)
        val okaybtn = dialog.findViewById<TextView>(R.id.okaybtn)
        message = dialog.findViewById<TextView>(R.id.message)
        val takeMeThereBtn = dialog.findViewById<TextView>(R.id.takeMeThereBtn)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val inset = InsetDrawable(
            ResourcesCompat.getDrawable(
                context.resources,
                R.drawable.dialogbg, null
            ), 60
        )
        dialog.window!!.setBackgroundDrawable(inset)
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        takeMeThereBtn.setOnClickListener {
            hideError()
            context.startActivity(Intent(context, MyDrinksActivity::class.java))
            (context as Activity).finish()
        }
        okaybtn.setOnClickListener {
            (context as Activity).finish()
            hideError()
        }
    }

    fun showError(validationMessage: String) {
        message.text = validationMessage
        dialog.show()
    }

    fun hideError() {
        dialog.dismiss()
    }
}