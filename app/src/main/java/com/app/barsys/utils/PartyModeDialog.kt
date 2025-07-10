package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.PartyModeChooseMixlist
import com.app.barsys.activities.StationSelectionActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.services.BluetoothService

class PartyModeDialog(
    context: Context,
    private val openPartyModeCleanDialog: OpenPartyModeCleanDialog? = null
) : Dialog(context) {
    private val mContext = context
    private val dialog = this
    private lateinit var btnNext: AppCompatButton

    interface OpenPartyModeCleanDialog {
        fun openPartyModeCleanDialog()
    }

    init {
        dialog.setContentView(R.layout.dialog_party_mode)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setLayout(layoutParams.width, layoutParams.height)
        dialog.window?.setGravity(Gravity.CENTER)
        val tvCleanStations = dialog.findViewById<TextView>(R.id.tvCleanStations)
        val ivClose = dialog.findViewById<ImageView>(R.id.ivClose)

        ivClose.setOnClickListener {
            HomeActivity.isFromPartyMode = false
            dialog.dismiss()
        }
        tvCleanStations.setOnClickListener {
            hideDialog()
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService?.btConnect!!) {
                openStationSelectionActivity()
            }
        }
    }

    private fun openStationSelectionActivity() {
        val intent = Intent(context, StationSelectionActivity::class.java)
        intent.putExtra(Constants.isFromStationCleanUp, false)//false to flush stations.
        ContextCompat.startActivity(context, intent, null)
    }

    private fun openActivity() {
        HomeActivity.isFromPartyMode = true
        val bundle = Bundle()
        bundle.putBoolean(Constants.isFromPartyMode, true)
        Config.startNewActivity(context, PartyModeChooseMixlist::class.java, bundle)
    }

    private fun setCustomViews() {
        btnNext = dialog.findViewById<AppCompatButton>(R.id.btnNext)
        var isStationPerished = false
        val stations = AppDatabase.getDatabase(context)?.stationDao()?.all
        if (!stations.isNullOrEmpty()) {
            for (station in stations) {
                val perishableIngredient = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                    ?.getPerishableById(station.ingredient)
                if (perishableIngredient != null && station.type == "1") {
                    val currentUTCTime = Config.getCurrentMillisForUTC()
                    val passedUTCTime = Config.getMillisFromTimeStamp(station.updated)
                    if (passedUTCTime < currentUTCTime) {
                        isStationPerished = true
                        break
                    }
                }
            }
        }

        if (isStationPerished) {
            btnNext.setTextColor(ContextCompat.getColorStateList(context, R.color.faded_black))
            btnNext.alpha = 0.7f
        } else {
            btnNext.setTextColor(ContextCompat.getColorStateList(context, R.color.black))
            btnNext.alpha = 1f
        }
        btnNext.setOnClickListener {
            hideDialog()
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService?.btConnect!!) {
                if (isStationPerished) {
                    openPartyModeCleanDialog?.openPartyModeCleanDialog()
                } else {
                    openActivity()
                }
            }
        }
    }

    fun showDialog() {
        setCustomViews()
        dialog.show()
    }

    fun hideDialog() {
        dialog.dismiss()
    }
}