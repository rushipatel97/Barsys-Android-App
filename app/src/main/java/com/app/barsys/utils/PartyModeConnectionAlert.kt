package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.services.BluetoothService
import java.util.logging.Handler

class PartyModeConnectionAlert(context: Context) : Dialog(context) {
    private val dialog = this
    private lateinit var tvNote: TextView
    init {
        dialog.setContentView(R.layout.dialog_party_mode_connection)
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.window?.setBackgroundDrawableResource(R.color.transparant)
        val layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setLayout(layoutParams.width, layoutParams.height)
        val btnConnect = dialog.findViewById<AppCompatButton>(R.id.btnConnect)
        val btnCancel = dialog.findViewById<AppCompatButton>(R.id.btnCancel)
        tvNote = dialog.findViewById<TextView>(R.id.tvNote)
        btnConnect.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService?.btConnect!!) {
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                    (context as HomeActivity).disconnectCoasterForPartyMode()
                    android.os.Handler(Looper.getMainLooper()).postDelayed({
                        (context as HomeActivity).openBtScanDialogFor360(isFromPartyMode = true)
                    }, 1000)
                }
            } else {
                (context as HomeActivity).openBtScanDialogFor360(isFromPartyMode = true)
            }
        }
        btnCancel.setOnClickListener {
            if (dialog.isShowing) {
                hideDialog()
            }
        }
        dialog.setCancelable(false)
    }
    fun showDialog() {
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
            tvNote.text = context.getString(R.string.str_connected_to_coaster_instead_to_360)
        } else {
            tvNote.text = context.getString(R.string.str_connect_barsys_360_to_access_party_mode)
        }
        dialog.show()
    }
    fun hideDialog() {
        dialog.dismiss()
    }
}