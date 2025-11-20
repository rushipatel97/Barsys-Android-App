package com.app.barsys.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import com.app.barsys.R

class MyProgressDialog private constructor(activity: Activity) :
    Dialog(activity, R.style.NewDialog) {

    companion object {
        private var dialog: MyProgressDialog? = null
        lateinit var progressBar: ProgressBar

        @JvmOverloads
        fun show(
            context: Context,
            title: CharSequence? = null,
            message: CharSequence? = null,
            indeterminate: Boolean = false,
            cancelable: Boolean = false,
            cancelListener: DialogInterface.OnCancelListener? = null
        ): MyProgressDialog? {
            val activity = context as? Activity ?: return null
            if (activity.isFinishing || activity.isDestroyed) return null
            dialog?.dismiss()

            dialog = MyProgressDialog(activity).apply {
                setTitle(title)
                setCancelable(cancelable)
                setOnCancelListener(cancelListener)
                val view = View.inflate(activity, R.layout.dialog_progressbar, null)
                progressBar = view.findViewById(R.id.progressBar)
                addContentView(
                    view, ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                )
                show()
            }
            return dialog
        }

        fun dismiss() {
            dialog?.let {
                if (it.isShowing) {
                    it.dismiss()
                }
            }
            dialog = null
        }
    }
}
