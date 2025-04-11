package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.app.barsys.R
import com.app.barsys.activities.StationSelectionActivity
import com.app.barsys.services.BluetoothService

class PartyModeCleanDialog(
    context: Context,
    private val openPartyModeCleanDialog: PartyModeCleanDialog.OpenPartyModelDialog? = null
) : Dialog(context) {
    private val dialog = this
    private lateinit var tvNote: TextView

    interface OpenPartyModelDialog {
        fun openPartyModeDialogCallback()
    }

    init {
        dialog.setContentView(R.layout.dialog_party_mode_clean)
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.window?.setBackgroundDrawableResource(R.color.transparant)
        val layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setLayout(layoutParams.width, layoutParams.height)
        val btnClean = dialog.findViewById<AppCompatButton>(R.id.btnClean)
        val btnCancel = dialog.findViewById<AppCompatButton>(R.id.btnCancel)
        tvNote = dialog.findViewById<TextView>(R.id.tvNote)
        tvNote.text = context.getString(R.string._barsys_360_requires_cleaning)
        btnClean.setOnClickListener {
            hideDialog()
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService?.btConnect!!) {
                openStationSelectionActivity()
            }
        }
        btnCancel.setOnClickListener {
            if (dialog.isShowing) {
                hideDialog()
                openPartyModeCleanDialog?.openPartyModeDialogCallback()
            }
        }
        dialog.setCancelable(false)
    }

    private fun openStationSelectionActivity() {
        val intent = Intent(context, StationSelectionActivity::class.java)
        intent.putExtra(Constants.isFromStationCleanUp, false)
        ContextCompat.startActivity(context, intent, null)
    }

    fun showDialog() {
        dialog.show()
    }

    fun hideDialog() {
        dialog.dismiss()
    }
}