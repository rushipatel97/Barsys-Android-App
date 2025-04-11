/*
package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import com.app.barsys.R

class PartyModeIngredientsMisMatchDialog private constructor(context: Context) : Dialog(context) {
    val dialog: Dialog = this
    init {
        dialog.setContentView(R.layout.dialog_party_mode_ingredients_mismatch)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setLayout(layoutParams.width, layoutParams.height)
        dialog.window?.setGravity(Gravity.CENTER)

    }
    fun showDialog() {
        show()
    }

    fun hideDialog() {
        dismiss()
    }

    companion object {
        class Builder {

        }
        fun build(): PartyModeIngredientsMisMatchDialog {
            return PartyModeIngredientsMisMatchDialog()
        }
    }
}*/
