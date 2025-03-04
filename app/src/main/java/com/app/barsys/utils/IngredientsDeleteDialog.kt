package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.graphics.drawable.InsetDrawable
import android.view.Gravity
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R


class IngredientsDeleteDialog(
    context: Context,
    customTabIngredientDeleteInterface: CustomTabIngredientDeleteInterface
) : Dialog(context) {
    private var dialog: Dialog = Dialog(context)
    private var subTitleTv: TextView
    private var mPosition: Int = -1
    private var mSelectedType: Int = -1

    interface CustomTabIngredientDeleteInterface {
        fun onDelete(selectedType: Int, position: Int)
    }

    init {
        dialog.setContentView(R.layout.dialog_delete_ingredients)
        subTitleTv = dialog.findViewById<TextView>(R.id.subTitleTv)
        val tvNo = dialog.findViewById<TextView>(R.id.tvNo)
        val tvYes = dialog.findViewById<TextView>(R.id.tvYes)
        tvYes.text = context.getString(R.string.set_delete_dialog_text_in_custom_tab_delete_dialog)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val inset = InsetDrawable(
            ResourcesCompat.getDrawable(
                context.resources,
                R.drawable.dialogbg,
                null
            ), 60
        ).apply {
            alpha = 150
        }
        dialog.window!!.setBackgroundDrawable(inset)
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        tvNo.setOnClickListener {
            dialog.dismiss()
        }
        tvYes.setOnClickListener {
            customTabIngredientDeleteInterface.onDelete(mSelectedType, mPosition)
            mSelectedType = -1
            mPosition = -1
        }
    }

    fun showMessage(validationMessage: String, selectedType: Int, position: Int) {
        mSelectedType = selectedType
        mPosition = position
        subTitleTv.text = "Do you want to delete “$validationMessage” from the list ?"
        dialog.show()
    }

    fun hideMessage() {
        dialog.dismiss()
    }
}