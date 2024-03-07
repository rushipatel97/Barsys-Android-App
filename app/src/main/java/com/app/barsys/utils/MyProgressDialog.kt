package com.app.barsys.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import com.app.barsys.R

class MyProgressDialog private constructor(context: Context) : Dialog(context, R.style.NewDialog) {
    companion object {
        lateinit var dialog: MyProgressDialog
        lateinit var progressBar: ProgressBar

        @JvmOverloads
        fun show(
            context: Context,
            title: CharSequence?,
            message: CharSequence?,
            indeterminate: Boolean = false,
            cancelable: Boolean = false,
            cancelListener: DialogInterface.OnCancelListener? = null
        ): MyProgressDialog {
            if (dialog == null || !dialog!!.isShowing) {
                dialog = MyProgressDialog(context)
                dialog!!.setTitle(title)
                dialog!!.setCancelable(cancelable)
                dialog!!.setOnCancelListener(cancelListener)
                val view = View.inflate(context, R.layout.dialog_progressbar, null)
                progressBar = view.findViewById(R.id.progressBar)
                dialog!!.addContentView(
                    view, ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                )
                if (!(context as Activity).isDestroyed && dialog!!.window != null) {
                    dialog!!.show()
                }
            }
            return dialog!!
        }
    }
}