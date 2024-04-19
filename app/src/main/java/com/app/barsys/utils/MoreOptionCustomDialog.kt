package com.app.barsys.utils

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import com.app.barsys.R

class MoreOptionCustomDialog(context: Context) : Dialog(context) {

    private var editTextView: TextView? = null
    private var deleteTextView: TextView? = null

    private var editClickListener: (() -> Unit)? = null
    private var deleteClickListener: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_more_option)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        editTextView = findViewById(R.id.editTextView)
        deleteTextView = findViewById(R.id.deleteTextView)

        editTextView?.setOnClickListener {
            editClickListener?.invoke()
            dismiss()
        }

        deleteTextView?.setOnClickListener {
            deleteClickListener?.invoke()
            dismiss()
        }
        val window = window
        val layoutParams = window?.attributes
        layoutParams?.gravity = Gravity.END
        //layoutParams?.horizontalMargin = dpToPx(1)
        layoutParams?.width = WindowManager.LayoutParams.WRAP_CONTENT
        window?.attributes = layoutParams
    }

    fun setEditClickListener(listener: () -> Unit) {
        editClickListener = listener
    }

    fun setDeleteClickListener(listener: () -> Unit) {
        deleteClickListener = listener
    }

    private fun dpToPx(dp: Int): Float {
        val density = context.resources.displayMetrics.density
        return (dp * density).toFloat()
    }
}
