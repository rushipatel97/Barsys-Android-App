package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R

class MoreOptionMixListCustomDialog(
    context: Context,
    private val anchorView: ImageView,
    val isShowEditOption: Boolean
) :
    Dialog(context) {

    private var editTextView: TextView? = null
    private var deleteTextView: TextView? = null

    private var editClickListener: (() -> Unit)? = null
    private var deleteClickListener: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_more_option_mix_list)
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

        if (isShowEditOption) {
            editTextView!!.visibility = View.VISIBLE
        } else {
            editTextView!!.visibility = View.GONE
        }

        // Calculate position of anchorView on screen
        val location = IntArray(2)
        anchorView.getLocationOnScreen(location)
        val anchorX = location[0]
        val anchorY = location[1]

        // Set dialog position relative to anchorView
        val windowParams = window?.attributes
        windowParams?.width = WindowManager.LayoutParams.WRAP_CONTENT
        windowParams?.gravity = Gravity.END or Gravity.TOP // Aligns to the right and top
        windowParams?.y =
            anchorY + anchorView.height // Adjust vertical position to below the anchorView
        window?.attributes = windowParams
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
